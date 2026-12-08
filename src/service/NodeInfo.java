package service;

// 맵 노드 하나의 화면 표시용 정보 (읽기 전용)
public class NodeInfo {
	public final int id;
	public final int floor;
	public final NodeType type;
	public final boolean cleared;

	public NodeInfo(int id, int floor, NodeType type, boolean cleared) {
		this.id = id;
		this.floor = floor;
		this.type = type;
		this.cleared = cleared;
	}
}