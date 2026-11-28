package com.windanesz.tracesofthefallen.entity.shaman;

// Animism = blue feathers (variant 0), Soul Flame = green (6), Pyromancy = red (9)
public enum SpellSchool {
	ANIMISM(0, "Animism"),
	SOUL_FLAME(1, "Soul Flame"),
	PYROMANCY(2, "Pyromancy"),
	SUPPORT(3, "Support");

	private final int schoolId;
	private final String displayName;

	SpellSchool(int schoolId, String displayName) {
		this.schoolId = schoolId;
		this.displayName = displayName;
	}

	public int getSchoolId() {
		return this.schoolId;
	}

	public String getDisplayName() {
		return this.displayName;
	}
}
