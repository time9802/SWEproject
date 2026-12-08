package service;

public class BattleEvent {
	public final EventType type; // 이벤트 종류
	public final String actor; // 행동한 캐릭터
	public final String target; // 대상 캐릭터
	public final boolean targetIsEnemy; // 대상이 적인지 (흔들릴 쪽)
	public final int amount; // 데미지 또는 회복량
	public final boolean success; // COIN일 때 성공 여부
	public final boolean dodged; // 회피했는지
	public final boolean targetDied; // 이걸로 죽었는지

	public BattleEvent(EventType type, String actor, String target, boolean targetIsEnemy, int amount, boolean success,
			boolean dodged, boolean targetDied) {
		this.type = type;
		this.actor = actor;
		this.target = target;
		this.targetIsEnemy = targetIsEnemy;
		this.amount = amount;
		this.success = success;
		this.dodged = dodged;
		this.targetDied = targetDied;
	}

	// 전투 로그 문장 (콘솔 테스트, 화면 로그에 같이 사용)
	@Override
	public String toString() {
		switch (type) {
		case COIN:
			return actor + "의 코인토스: " + (success ? "성공! 추가 공격" : "실패");
		case HEAL:
			return actor + "이(가) " + target + "을(를) " + amount + " 회복";
		default:
			if (dodged)
				return target + "이(가) " + actor + "의 공격을 회피!";
			String msg = actor + " → " + target + " " + amount + " 데미지";
			if (type == EventType.EXTRA_ATTACK)
				msg = "[추가] " + msg;
			if (type == EventType.INSTANT_KILL)
				msg = "[즉사기] " + msg;
			if (targetDied)
				msg += " (" + target + " 쓰러짐)";
			return msg;
		}
	}
}