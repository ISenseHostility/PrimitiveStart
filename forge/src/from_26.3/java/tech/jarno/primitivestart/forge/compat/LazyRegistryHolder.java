package tech.jarno.primitivestart.forge.compat;

import com.mojang.datafixers.util.Either;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraftforge.registries.RegistryObject;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * A reference holder for a registry entry that Forge has not registered yet.
 * The key is known up front; everything else is read from the real holder once the entry is registered.
 * ({@link Holder} is sealed, so this has to extend {@link Holder.Reference}; it overrides everything that
 * reads the reference's own state.)
 */
public final class LazyRegistryHolder<T> extends Holder.Reference<T> {

    private final RegistryObject<T> registryObject;

    public LazyRegistryHolder(RegistryObject<T> registryObject) {
        super(Type.STAND_ALONE, new HolderOwner<>() {
        }, registryObject.getKey(), null);
        this.registryObject = registryObject;
    }

    /** The real holder, once the entry is registered. (Forge's getHolder() throws before that for some registries.) */
    private Optional<Holder<T>> registered() {
        return registryObject.isPresent() ? registryObject.getHolder() : Optional.empty();
    }

    private Holder<T> resolve() {
        return registered()
                .orElseThrow(() -> new IllegalStateException("Registry entry " + registryObject.getKey() + " is not registered yet"));
    }

    @Override
    public ResourceKey<T> key() {
        return registryObject.getKey();
    }

    @Override
    public T value() {
        return resolve().value();
    }

    @Override
    public boolean isBound() {
        return registered().map(Holder::isBound).orElse(false);
    }

    @Override
    public boolean areComponentsBound() {
        return registered().map(Holder::areComponentsBound).orElse(false);
    }

    @Override
    public boolean is(Identifier id) {
        return key().identifier().equals(id);
    }

    @Override
    public boolean is(ResourceKey<T> resourceKey) {
        return key().equals(resourceKey);
    }

    @Override
    public boolean is(Predicate<ResourceKey<T>> predicate) {
        return predicate.test(key());
    }

    @Override
    public boolean is(TagKey<T> tag) {
        return registered().map(holder -> holder.is(tag)).orElse(false);
    }

    @Override
    public boolean is(Holder<T> other) {
        return other.is(key());
    }

    @Override
    public Stream<TagKey<T>> tags() {
        return registered().map(Holder::tags).orElseGet(Stream::empty);
    }

    @Override
    public DataComponentMap components() {
        return resolve().components();
    }

    @Override
    public Either<ResourceKey<T>, T> unwrap() {
        return Either.left(key());
    }

    @Override
    public Optional<ResourceKey<T>> unwrapKey() {
        return Optional.of(key());
    }

    @Override
    public Kind kind() {
        return Kind.REFERENCE;
    }

    @Override
    public boolean canSerializeIn(HolderOwner<T> owner) {
        return registered().map(holder -> holder.canSerializeIn(owner)).orElse(false);
    }

    @Override
    public String toString() {
        return "LazyRegistryHolder{" + key() + "}";
    }
}
