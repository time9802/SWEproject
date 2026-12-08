package model;

import java.util.Random;
import service.ActionType;
import java.util.ArrayList;
import java.util.List;
import service.BattleEvent;
import service.EventType;

public class GameCharacter {
	private String name; // (수업 코드)
	private int healthPoint; // (수업 코드)
	private int maxHp; // 최대 HP
	private int mp; // 현재 MP
	private int maxMp; // 최대 MP
	private int attack; // 기본 공격 데미지
	private int skillPower; // 스킬 데미지 또는 회복량
	private int skillCost; // 스킬 MP 소모량

	/* Constructors (수업 코드 3개 유지) */
	public GameCharacter() {
		this("No name yet", 100);
	}

	public GameCharacter(String characterName) {
		this(characterName, 100);
	}

	public GameCharacter(String characterName, int initialHp) {
		this(characterName, initialHp, 0, 10, 0, 0); // 나머지는 기본값
	}

	// 게임에서 실제로 쓰는 생성자
	public GameCharacter(String characterName, int initialHp, int initialMp, int attack, int skillPower,
			int skillCost) {
		name = characterName;
		healthPoint = initialHp;
		maxHp = initialHp;
		mp = initialMp;
		maxMp = initialMp;
		this.attack = attack;
		this.skillPower = skillPower;
		this.skillCost = skillCost;
	}

	/* Methods */
	public void printStatus() // (수업 코드 확장)
	{
		System.out.println("Name: " + name);
		System.out.println("Health point: " + healthPoint + "/" + maxHp);
		System.out.println("MP: " + mp + "/" + maxMp);
		System.out.println("Attack: " + attack + ", Skill: " + skillPower);
		System.out.println();
	}

	/* Getters */
	public String getName() {
		return name;
	}

	public int getHp() {
		return healthPoint;
	}

	public int getMaxHp() {
		return maxHp;
	}

	public int getMp() {
		return mp;
	}

	public int getMaxMp() {
		return maxMp;
	}

	public int getAttack() {
		return attack;
	}

	public int getSkillPower() {
		return skillPower;
	}

	public int getSkillCost() {
		return skillCost;
	}

	public boolean isAlive() {
		return healthPoint > 0;
	}

	// 회피 판정: 기본은 회피 못 함 (암살자만 오버라이딩)
	public boolean tryDodge(Random random) {
		return false;
	}

	// 데미지를 받고 실제로 깎인 HP를 반환 (0 밑으로 안 내려감)
	public int takeDamage(int damage) {
		if (!isAlive())
			return 0;
		int real = Math.min(damage, healthPoint);
		healthPoint -= real;
		return real;
	}

	// HP 회복, 실제 회복량 반환 (죽은 캐릭터는 안 됨)
	public int heal(int amount) {
		if (!isAlive())
			return 0;
		int before = healthPoint;
		healthPoint = Math.min(maxHp, healthPoint + amount);
		return healthPoint - before;
	}

	// MP 회복, 실제 회복량 반환
	public int restoreMp(int amount) {
		if (!isAlive())
			return 0;
		int before = mp;
		mp = Math.min(maxMp, mp + amount);
		return mp - before;
	}

	// MP 소모 (부족하면 false)
	public boolean useMp(int amount) {
		if (mp < amount)
			return false;
		mp -= amount;
		return true;
	}

	// HP·MP 최대로 (죽은 캐릭터도 부활)
	public void fullRestore() {
		healthPoint = maxHp;
		mp = maxMp;
	}

	// 기본 공격 또는 스킬 수치 +value
	public void addStat(ActionType stat, int value) {
		if (stat == ActionType.ATTACK)
			attack += value;
		else
			skillPower += value;
	}

	// 기본 공격 또는 스킬 수치 ×rate (반올림)
	public void multiplyStat(ActionType stat, double rate) {
		if (stat == ActionType.ATTACK)
			attack = (int) Math.round(attack * rate);
		else
			skillPower = (int) Math.round(skillPower * rate);
	}

	// 목록에서 살아 있는 캐릭터 중 하나를 랜덤으로 고름 (없으면 null)
	// <T extends GameCharacter>: Ally 목록이든 Enemy 목록이든 받을 수 있게 하는 문법
	protected static <T extends GameCharacter> T randomAlive(List<T> list, Random random) {
		List<T> alive = new ArrayList<>();
		for (T c : list) {
			if (c.isAlive())
				alive.add(c);
		}
		if (alive.isEmpty())
			return null;
		return alive.get(random.nextInt(alive.size()));
	}

	// 대상을 공격: 회피 판정 → 안 피했으면 데미지 → 결과를 BattleEvent로 반환
	protected BattleEvent attackTarget(GameCharacter target, int damage, EventType type, boolean targetIsEnemy,
			Random random) {
		if (target.tryDodge(random)) {
			return new BattleEvent(type, name, target.getName(), targetIsEnemy, 0, false, true, false);
		}
		int real = target.takeDamage(damage);
		return new BattleEvent(type, name, target.getName(), targetIsEnemy, real, false, false, !target.isAlive());
	}
}