package battle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import model.Ally;
import model.BossEnemy;
import model.EliteEnemy;
import model.Enemy;
import model.Party;
import service.ActionType;
import service.BattleEvent;
import service.EventType;
import service.NodeType;

// 전투 한 번을 진행: 차례 관리, 코인토스, 적 턴, 승패 판정
public class BattleManager {
	private final Party party;
	private final List<Enemy> enemies;
	private final Random random;
	private int currentActor; // 지금 행동할 파티원 번호
	private int round = 1; // 라운드 (보스 즉사기 계산용)

	public BattleManager(Party party, List<Enemy> enemies, Random random) {
		this.party = party;
		this.enemies = enemies;
		this.random = random;
		this.currentActor = nextAliveAfter(-1); // 첫 번째 살아 있는 파티원부터
	}

	// 노드 종류에 맞는 적 생성
	public static List<Enemy> createEnemies(NodeType type) {
		List<Enemy> list = new ArrayList<>();
		if (type == NodeType.NORMAL) {
			list.add(new Enemy("몬스터A"));
			list.add(new Enemy("몬스터B"));
			list.add(new Enemy("몬스터C"));
		} else if (type == NodeType.ELITE) {
			list.add(new EliteEnemy("엘리트A"));
			list.add(new EliteEnemy("엘리트B"));
		} else if (type == NodeType.BOSS) {
			list.add(new BossEnemy());
		}
		return list;
	}

	// 현재 파티원이 행동 → 코인토스 → (마지막 파티원이면) 적 턴
	public List<BattleEvent> act(ActionType action) {
		if (isOver())
			throw new IllegalStateException("전투가 이미 끝났습니다.");
		Ally actor = party.getMembers().get(currentActor);
		if (action == ActionType.SKILL && !actor.canUseSkill())
			throw new IllegalStateException("MP가 부족합니다.");

		List<BattleEvent> events = new ArrayList<>();

		// 1. 기본 공격 또는 스킬
		if (action == ActionType.ATTACK)
			events.add(actor.basicAttack(enemies, random, false));
		else
			events.addAll(actor.useSkill(party.getMembers(), enemies, random));

		// 2. 코인토스 (적이 남아 있을 때만)
		if (!allEnemiesDead()) {
			boolean success = random.nextInt(100) < party.getCoinRate();
			events.add(
					new BattleEvent(EventType.COIN, actor.getName(), actor.getName(), false, 0, success, false, false));
			if (success)
				events.add(actor.basicAttack(enemies, random, true));
		}

		// 3. 적 전멸이면 승리 처리 후 끝
		if (allEnemiesDead()) {
			party.afterBattleHeal();
			return events;
		}

		// 4. 다음 파티원으로. 더 없으면 적 턴 후 다음 라운드
		int next = nextAliveAfter(currentActor);
		if (next != -1) {
			currentActor = next;
		} else {
			enemyTurn(events);
			round++;
			if (!party.isAllDead())
				currentActor = nextAliveAfter(-1);
		}
		return events;
	}

	// 적 턴: 살아 있는 적이 순서대로 행동
	private void enemyTurn(List<BattleEvent> events) {
		for (Enemy e : enemies) {
			if (party.isAllDead())
				break;
			if (e.isAlive())
				events.addAll(e.act(party.getMembers(), round, random));
		}
	}

	// index 다음의 살아 있는 파티원 번호 (없으면 -1)
	private int nextAliveAfter(int index) {
		List<Ally> members = party.getMembers();
		for (int i = index + 1; i < members.size(); i++) {
			if (members.get(i).isAlive())
				return i;
		}
		return -1;
	}

	public boolean allEnemiesDead() {
		for (Enemy e : enemies)
			if (e.isAlive())
				return false;
		return true;
	}

	public boolean isOver() {
		return allEnemiesDead() || party.isAllDead();
	}

	public boolean isWin() {
		return allEnemiesDead();
	}

	public List<Enemy> getEnemies() {
		return enemies;
	}

	public int getCurrentActor() {
		return currentActor;
	}

	public int getRound() {
		return round;
	}
}