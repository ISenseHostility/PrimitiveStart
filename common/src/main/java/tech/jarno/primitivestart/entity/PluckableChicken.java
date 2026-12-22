package tech.jarno.primitivestart.entity;

/** Implemented on every chicken by {@code ChickenMixin}, which also saves the value with the chicken. */
public interface PluckableChicken {

    /** {@link #primitivestart$getPluckedAt()} of a chicken that was never plucked. */
    long NEVER_PLUCKED = -1L;

    /** The game time at which this chicken was last plucked. */
    long primitivestart$getPluckedAt();

    void primitivestart$setPluckedAt(long gameTime);
}
