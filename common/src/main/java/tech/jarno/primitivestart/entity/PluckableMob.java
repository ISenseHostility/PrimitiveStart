package tech.jarno.primitivestart.entity;

/** Implemented on every mob by {@code PluckableMobMixin}, which also saves the value with the mob. */
public interface PluckableMob {

    /** {@link #primitivestart$getPluckedAt()} of a mob that was never plucked. */
    long NEVER_PLUCKED = -1L;

    /** The game time at which this mob was last plucked. */
    long primitivestart$getPluckedAt();

    void primitivestart$setPluckedAt(long gameTime);
}
