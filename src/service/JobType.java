package service;

public enum JobType {
	WARRIOR("전사"), MAGE("마법사"), HEALER("힐러"), ARCHER("궁수"), ASSASSIN("암살자");

	private final String koreanName; // 화면에 보여줄 이름

	JobType(String koreanName) {
		this.koreanName = koreanName;
	}

	public String getKoreanName() {
		return koreanName;
	}
}