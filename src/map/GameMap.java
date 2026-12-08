package map;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import service.NodeType;

// 5층 맵: 1층 시작 1개, 2~4층 3개씩(랜덤 종류), 5층 보스 1개
public class GameMap {
	private static final int[] NODES_PER_FLOOR = { 1, 3, 3, 3, 1 };

	private final List<List<MapNode>> floors = new ArrayList<>();
	private MapNode current; // 현재 위치 (시작 전 null)

	public GameMap(Random random) {
		int id = 0;
		for (int f = 0; f < NODES_PER_FLOOR.length; f++) {
			List<MapNode> floor = new ArrayList<>();
			for (int i = 0; i < NODES_PER_FLOOR[f]; i++) {
				floor.add(new MapNode(id++, f, typeOf(f, random)));
			}
			floors.add(floor);
		}
	}

	// 층에 따라 노드 종류 결정
	private NodeType typeOf(int floor, Random random) {
		if (floor == 0)
			return NodeType.START;
		if (floor == NODES_PER_FLOOR.length - 1)
			return NodeType.BOSS;
		int r = random.nextInt(100);
		if (r < 50)
			return NodeType.NORMAL; // 50%
		if (r < 70)
			return NodeType.ELITE; // 20%
		return NodeType.SPECIAL; // 30%
	}

	// 지금 갈 수 있는 노드: 시작 전이면 시작 노드, 아니면 다음 층 전부
	public List<MapNode> getSelectable() {
		if (current == null)
			return floors.get(0);
		int next = current.getFloor() + 1;
		if (next >= floors.size())
			return new ArrayList<>();
		return floors.get(next);
	}

	// 노드로 이동 (갈 수 없는 노드면 예외)
	public MapNode moveTo(int nodeId) {
		for (MapNode n : getSelectable()) {
			if (n.getId() == nodeId) {
				current = n;
				return n;
			}
		}
		throw new IllegalArgumentException("갈 수 없는 노드입니다: " + nodeId);
	}

	public List<MapNode> getAllNodes() {
		List<MapNode> all = new ArrayList<>();
		for (List<MapNode> floor : floors)
			all.addAll(floor);
		return all;
	}

	public MapNode getCurrent() {
		return current;
	}
}