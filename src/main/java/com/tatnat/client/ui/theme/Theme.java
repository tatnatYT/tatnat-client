package com.tatnat.client.ui.theme;

/**
 * The menu palette: flat dark slate surfaces, hairline borders and one purple accent (the Eclipse
 * logo). Every colour in the menus comes from here so the look can be retuned in one place.
 * Values are ARGB.
 */
public final class Theme {
	private Theme() {
	}

	/** Main panel and sidebar (slightly see-through, the world shows faintly behind). */
	public static final int BACKGROUND = 0xEB131315;
	/** Mod cards, setting rows, inputs. */
	public static final int PANEL = 0xFF1C1D25;
	/** Hovered card / row. */
	public static final int HOVER = 0xFF23252E;
	/** Accent purple (tab, active toggles, selections). */
	public static final int ACCENT = 0xFF8A63E8;
	/** Text on top of the accent. */
	public static final int ON_ACCENT = 0xFFFFFFFF;
	/** Primary text. */
	public static final int TEXT = 0xFFE8E7F0;
	/** Secondary text and inactive icons. */
	public static final int TEXT_MUTED = 0xFF9593A3;
	/** On / success. */
	public static final int SUCCESS = 0xFF4CAF50;
	/** Off / danger. */
	public static final int DANGER = 0xFFEF5350;

	/** HUD editor snap guides. */
	public static final int GUIDE = 0xFFFFFF00;
	/** Thin separators. */
	public static final int DIVIDER = 0xFF2C2C30;
	/** Off toggle track, slider track, unselected pills. */
	public static final int TRACK = 0xFF30323D;
	/** Knob of an off toggle. */
	public static final int KNOB_OFF = 0xFF6B6B70;
	/** Large mod icons on cards. */
	public static final int ICON = 0xFFF0EFF8;
	/** Mod icons while the mod is off. */
	public static final int ICON_OFF = 0xFF7F7D8E;

	/** The menu window: flat slate, barely see-through. */
	public static final int WINDOW_TOP = 0xF5131419;
	public static final int WINDOW_BOTTOM = 0xF5131419;
	/** The sidebar strip inside the window (drawn over the window). */
	public static final int RAIL = 0x0AFFFFFF;
	/** Hairline border around the window and on cards. */
	public static final int BORDER = 0x14FFFFFF;
	public static final int BORDER_HOVER = 0x2EFFFFFF;
	/** Cards and rows (top and bottom match: flat). */
	public static final int CARD_TOP = 0xFF1C1D25;
	public static final int CARD_BOTTOM = 0xFF1C1D25;
	public static final int CARD_HOVER_TOP = 0xFF23252E;
	public static final int CARD_HOVER_BOTTOM = 0xFF23252E;
	/** Highlighted information cards. */
	public static final int CARD_ON_TOP = 0xFF1C1D25;
	public static final int CARD_ON_BOTTOM = 0xFF1C1D25;
	/** The accent at low strength: active nav item, selected pills, the wash on enabled cards. */
	public static final int ACCENT_SOFT = 0x2E8A63E8;
	/** Top of accent surfaces (matches ACCENT: flat). */
	public static final int ACCENT_LIGHT = 0xFF8A63E8;

	/** Corner radii in design pixels. */
	public static final int RADIUS_SMALL = 4;
	public static final int RADIUS = 7;
	public static final int RADIUS_LARGE = 8;
	public static final int RADIUS_CARD = 10;
	public static final int RADIUS_WINDOW = 14;
}
