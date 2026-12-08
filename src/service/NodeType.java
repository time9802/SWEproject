package service;

public enum NodeType {
	START("시작"), NORMAL("일반"), ELITE("엘리트"), SPECIAL("특수방"), BOSS("보스");

	private final String koreanName;

	NodeType(String koreanName) {
		this.koreanName = koreanName;
	}

	public String getKoreanName() {
		return koreanName;
	}
}