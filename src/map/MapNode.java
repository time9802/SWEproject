package map;

import service.NodeType;

// 맵의 노드 하나
public class MapNode {
	private final int id; // 노드 번호
	private final int floor; // 층 (0~4, 화면에는 1~5층)
	private final NodeType type; // 노드 종류
	private boolean cleared; // 클리어 여부

	public MapNode(int id, int floor, NodeType type) {
		this.id = id;
		this.floor = floor;
		this.type = type;
	}

	public int getId() {
		return id;
	}

	public int getFloor() {
		return floor;
	}

	public NodeType getType() {
		return type;
	}

	public boolean isCleared() {
		return cleared;
	}

	public void setCleared() {
		cleared = true;
	}
}