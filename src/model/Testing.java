package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import service.BattleEvent;
import service.JobType;

public class Testing {
	public static void main(String[] args) {
		Random random = new Random();
		List<Ally> party = new ArrayList<>();
		party.add(Ally.create(JobType.WARRIOR));
		party.add(Ally.create(JobType.ASSASSIN));

		List<Enemy> enemies = new ArrayList<>();
		enemies.add(new Enemy("몬스터A"));
		enemies.add(new EliteEnemy("엘리트A"));
		enemies.add(new BossEnemy());

		System.out.println(party.get(0).basicAttack(enemies, random, false)); // 전사 기본 공격
		for (BattleEvent e : party.get(0).useSkill(party, enemies, random)) // 전사 광역기
			System.out.println(e);
		for (BattleEvent e : enemies.get(2).act(party, 4, random)) // 보스 4라운드 즉사기
			System.out.println(e);

		for (Ally a : party)
			a.printStatus();
	}
}