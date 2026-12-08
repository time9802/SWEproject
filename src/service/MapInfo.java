package service;

import java.util.List;

// 맵 화면 표시용 정보 (읽기 전용)
public class MapInfo {
	public final List<NodeInfo> nodes;
	public final int currentNodeId; // 시작 전 -1

	public MapInfo(List<NodeInfo> nodes, int currentNodeId) {
		this.nodes = nodes;
		this.currentNodeId = currentNodeId;
	}
}