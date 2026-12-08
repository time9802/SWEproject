package service;

// 캐릭터 하나의 화면 표시용 정보 (읽기 전용)
public class CharacterInfo {
	public final String name;
	public final int hp, maxHp;
	public final int mp, maxMp;
	public final int attack, skillPower, skillCost;
	public final boolean alive;

	public CharacterInfo(String name, int hp, int maxHp, int mp, int maxMp, int attack, int skillPower, int skillCost,
			boolean alive) {
		this.name = name;
		this.hp = hp;
		this.maxHp = maxHp;
		this.mp = mp;
		this.maxMp = maxMp;
		this.attack = attack;
		this.skillPower = skillPower;
		this.skillCost = skillCost;
		this.alive = alive;
	}
}