package battle;

import java.util.Random;
import model.Ally;
import model.Party;
import service.ActionType;
import service.BattleEvent;
import service.JobType;
import service.NodeType;

public class BattleTest {
	public static void main(String[] args) {
		Random random = new Random();
		Party party = new Party();
		party.add(Ally.create(JobType.WARRIOR));
		party.add(Ally.create(JobType.MAGE));

		NodeType[] nodes = { NodeType.NORMAL, NodeType.ELITE, NodeType.BOSS };
		for (NodeType node : nodes) {
			System.out.println("===== " + node.getKoreanName() + " 전투 =====");
			BattleManager battle = new BattleManager(party, BattleManager.createEnemies(node), random);

			while (!battle.isOver()) {
				Ally actor = party.getMembers().get(battle.getCurrentActor());
				ActionType action = actor.canUseSkill() ? ActionType.SKILL : ActionType.ATTACK;
				System.out.println("[라운드 " + battle.getRound() + "] " + actor.getName()
						+ (action == ActionType.SKILL ? " 스킬" : " 기본 공격"));
				for (BattleEvent e : battle.act(action))
					System.out.println("  " + e);
			}

			if (battle.isWin()) {
				System.out.println(">> 승리!");
				for (Ally a : party.getMembers())
					System.out.println("   " + a.getName() + " HP " + a.getHp() + "/" + a.getMaxHp() + " MP "
							+ a.getMp() + "/" + a.getMaxMp());
			} else {
				System.out.println(">> 게임오버");
				break;
			}
		}
	}
}