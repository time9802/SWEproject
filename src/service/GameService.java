package service;

import java.util.List;

// 프론트엔드와 백엔드의 약속 (핵심 인터페이스)
public interface GameService {
	// 게임 시작, 캐릭터
	void startNewGame();

	List<JobType> getAvailableJobs();

	void addCharacter(JobType job);

	// 맵
	MapInfo getMap();

	List<Integer> getSelectableNodes();

	NodeType enterNode(int nodeId);

	// 전투
	BattleState getBattleState();

	List<BattleEvent> act(ActionType action);

	boolean isBattleOver();

	boolean isGameOver();

	boolean isGameClear();

	// 보상, 특수방
	void chooseReward(ActionType stat);

	void enhance(ActionType stat);

	void increaseCoinRate();

	void fullHeal();
}