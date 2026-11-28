package com.example.darkhorror;

/**
 * SAARI SETTINGS YAHAN HAIN. Edit karo, phir dobara build karo.
 */
public final class HorrorConfig {
    private HorrorConfig() {}

    // ---------- Loading screen ----------
    /** Loading screen poori black ho (true/false) */
    public static final boolean BLACK_LOADING_SCREEN = true;

    // ---------- Sleep ----------
    /** Sone se rok do */
    public static final boolean BLOCK_SLEEPING = true;
    /** Bade text me jo dikhega */
    public static final String SLEEP_TITLE = "YOU CAN'T SLEEP!";
    /** Chhota text title ke neeche */
    public static final String SLEEP_SUBTITLE = "Something is watching you...";
    /** Scary animation kitni der chale (20 ticks = 1 second) */
    public static final int SLEEP_SCARE_TICKS = 60;

    // ---------- Andhera / Fog ----------
    /** Din me bhi kitna andhera (0.0 = nahi, 1.0 = poora black) */
    public static final float DAY_DARKNESS = 0.30f;
    /** Cave/andhere me max andhera */
    public static final float MAX_DARKNESS = 0.88f;
    /** Fog (dhundh) kitni zyada (0.0 - 0.5) */
    public static final float FOG_STRENGTH = 0.14f;
    /** Screen ke kono me red-dark blur kitna (0.0 - 1.0) */
    public static final float VIGNETTE_STRENGTH = 0.8f;

    // ---------- Dynamic light ----------
    /** Hath me torch/lantern etc. ho to aas paas light (true/false) */
    public static final boolean DYNAMIC_LIGHT = true;

    // ---------- Scary zone (bohot andhera) ----------
    /** Is light level ya usse kam par: screen shake + glitch + RUN! text (0-15) */
    public static final int SCARY_LIGHT_LEVEL = 2;
    /** Shake kitna tez (0 = band) */
    public static final float SHAKE_STRENGTH = 1.0f;
    /** Jo text dikhega bhaagne ke liye */
    public static final String RUN_TEXT = "RUN!";

    // ---------- Scary smiley face ----------
    /** Is light level ya usse kam par face aa sakta hai (0-15) */
    public static final int FACE_LIGHT_LEVEL = 3;
    /** Har tick me 1/N chance. Chhota number = zyada baar */
    public static final int FACE_CHANCE = 150;
    /** Do faces ke beech minimum gap (ticks) */
    public static final int FACE_COOLDOWN_TICKS = 200;
    /** Face kitni der dikhe (ticks) */
    public static final int FACE_DURATION_TICKS = 12;
}
