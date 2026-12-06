package com.comp2042.view.audio;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SoundManagerTest {

    @AfterEach
    void restoreUnmutedState() {
        SoundManager.getInstance().setMuted(false);
    }

    @Test
    void getInstanceAlwaysReturnsSameSingletonInstance() {
        SoundManager first = SoundManager.getInstance();
        SoundManager second = SoundManager.getInstance();
        assertSame(first, second, "SoundManager should return the exact same singleton instance");
    }

    @Test
    void muteAndToggleUpdateMutedState() {
        SoundManager manager = SoundManager.getInstance();
        manager.setMuted(false);
        assertFalse(manager.isMuted());

        assertTrue(manager.toggleMute(), "First toggle should mute audio");
        assertTrue(manager.isMuted());

        assertFalse(manager.toggleMute(), "Second toggle should unmute audio");
        assertFalse(manager.isMuted());
    }

    @Test
    void playWhenMutedOrWithNullEffectDoesNotThrow() {
        SoundManager manager = SoundManager.getInstance();
        manager.setMuted(true);
        assertDoesNotThrow(() -> manager.play(SoundEffect.COIN));
        assertDoesNotThrow(() -> manager.play(SoundEffect.GAME_OVER));
        assertDoesNotThrow(() -> manager.play(null));
    }
}
