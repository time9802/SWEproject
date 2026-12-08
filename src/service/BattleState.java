package service;

import java.util.List;

// 전투 화면 표시용 정보 (읽기 전용)
public class BattleState {
	public final List<CharacterInfo> party;
	public final List<CharacterInfo> enemies;
	public final int currentActor; // 지금 행동할 파티원 번호
	public final int round;
	public final int coinRate;

	public BattleState(List<CharacterInfo> party, List<CharacterInfo> enemies, int currentActor, int round,
			int coinRate) {
		this.party = party;
		this.enemies = enemies;
		this.currentActor = currentActor;
		this.round = round;
		this.coinRate = coinRate;
	}
}