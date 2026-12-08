package service;

import java.util.List;
import java.util.Random;

// 콘솔 전체 흐름 테스트: GameService만 사용해서 게임 한 판 (프론트엔드처럼 호출)
public class GameTest {
	public static void main(String[] args) {
		Random pick = new Random();
		GameService game = new GameServiceImpl();
		game.startNewGame();

		// 1층 시작 노드: 직업 2개 선택
		game.enterNode(game.getSelectableNodes().get(0));
		game.addCharacter(JobType.WARRIOR);
		game.addCharacter(JobType.MAGE);
		System.out.println("파티: 전사, 마법사");

		while (!game.isGameOver() && !game.isGameClear()) {
			List<Integer> choices = game.getSelectableNodes();
			int nodeId = choices.get(pick.nextInt(choices.size()));
			NodeType type = game.enterNode(nodeId);
			System.out.println("\n>> " + type.getKoreanName() + " 노드 진입 (id " + nodeId + ")");

			if (type == NodeType.SPECIAL) {
				if (!game.getAvailableJobs().isEmpty()) {
					JobType job = game.getAvailableJobs().get(0);
					game.addCharacter(job);
					System.out.println("특수방: 동료 추가 → " + job.getKoreanName());
				} else {
					game.fullHeal();
					System.out.println("특수방: 전체 회복");
				}
				continue;
			}

			while (!game.isBattleOver()) {
				BattleState s = game.getBattleState();
				CharacterInfo actor = s.party.get(s.currentActor);
				ActionType action = actor.mp >= actor.skillCost ? ActionType.SKILL : ActionType.ATTACK;
				for (BattleEvent e : game.act(action))
					System.out.println("  " + e);
			}

			if (game.isGameOver())
				System.out.println("== 게임오버 ==");
			else if (game.isGameClear())
				System.out.println("== 게임 클리어! ==");
			else {
				game.chooseReward(ActionType.SKILL);
				System.out.println("승리! 보상: 스킬 강화");
			}
		}
	}
}