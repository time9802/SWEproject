package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import service.BattleEvent;
import service.EventType;
import service.JobType;

public abstract class Ally extends GameCharacter {
	private final JobType job;

	public Ally(JobType job, int hp, int mp, int attack, int skillPower, int skillCost) {
		super(job.getKoreanName(), hp, mp, attack, skillPower, skillCost); // 이름은 "전사" 등
		this.job = job;
	}

	public JobType getJob() {
		return job;
	}

	// 스킬 사용 가능 여부 (살아 있고 MP 충분)
	public boolean canUseSkill() {
		return isAlive() && getMp() >= getSkillCost();
	}

	// 기본 공격: 랜덤 적 1명 (extra가 true면 코인토스 추가 공격)
	public BattleEvent basicAttack(List<Enemy> enemies, Random random, boolean extra) {
		Enemy target = randomAlive(enemies, random);
		if (target == null)
			return null;
		EventType type = extra ? EventType.EXTRA_ATTACK : EventType.ATTACK;
		return attackTarget(target, getAttack(), type, true, random);
	}

	// 스킬 사용: MP 소모는 여기서 공통 처리, 효과는 직업마다 다름
	public List<BattleEvent> useSkill(List<Ally> party, List<Enemy> enemies, Random random) {
		useMp(getSkillCost());
		return skillEffect(party, enemies, random);
	}

	// 직업마다 오버라이딩: 아래 세 가지 중 하나를 호출
	protected abstract List<BattleEvent> skillEffect(List<Ally> party, List<Enemy> enemies, Random random);

	// 광역 공격: 살아 있는 적 전원
	protected List<BattleEvent> aoeAttack(List<Enemy> enemies, Random random) {
		List<BattleEvent> events = new ArrayList<>();
		for (Enemy e : enemies) {
			if (e.isAlive())
				events.add(attackTarget(e, getSkillPower(), EventType.SKILL, true, random));
		}
		return events;
	}

	// 단일 공격: 랜덤 적 1명
	protected List<BattleEvent> singleAttack(List<Enemy> enemies, Random random) {
		List<BattleEvent> events = new ArrayList<>();
		Enemy target = randomAlive(enemies, random);
		if (target != null)
			events.add(attackTarget(target, getSkillPower(), EventType.SKILL, true, random));
		return events;
	}

	// 아군 회복: 살아 있는 파티원 HP +스킬력, MP +스킬력/2
	protected List<BattleEvent> healParty(List<Ally> party) {
		List<BattleEvent> events = new ArrayList<>();
		for (Ally a : party) {
			if (!a.isAlive())
				continue;
			int healed = a.heal(getSkillPower());
			a.restoreMp(getSkillPower() / 2);
			events.add(new BattleEvent(EventType.HEAL, getName(), a.getName(), false, healed, false, false, false));
		}
		return events;
	}

	// 직업으로 캐릭터 만들기 (시작방, 특수방 동료 추가에서 사용)
	public static Ally create(JobType job) {
		switch (job) {
		case WARRIOR:
			return new Warrior();
		case MAGE:
			return new Mage();
		case HEALER:
			return new Healer();
		case ARCHER:
			return new Archer();
		default:
			return new Assassin();
		}
	}
}