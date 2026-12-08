package service;

public enum EventType {
	ATTACK, // 기본 공격
	SKILL, // 공격 스킬
	COIN, // 코인토스 결과
	EXTRA_ATTACK, // 코인 성공 추가 공격
	HEAL, // 힐러 회복
	INSTANT_KILL // 보스 즉사기
}