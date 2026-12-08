package ui;

import java.awt.Image;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;
import service.NodeType;

// images 폴더의 그림을 불러오고, 한 번 불러온 건 저장해서 재사용
public class Images {
	private static final Map<String, Image> cache = new HashMap<>();

	public static Image get(String file) {
		return cache.computeIfAbsent(file, f -> new ImageIcon("images/" + f + ".png").getImage());
	}

	// 맵 노드 종류 → 그림 (시작 노드는 그림 없이 글자)
	public static Image forNode(NodeType type) {
		switch (type) {
		case NORMAL:
			return get("normal");
		case ELITE:
			return get("elite");
		case BOSS:
			return get("boss");
		case SPECIAL:
			return get("special");
		default:
			return null;
		}
	}

	// 캐릭터 이름 → 그림
	public static Image forCharacter(String name) {
		if (name.startsWith("몬스터"))
			return get("normal");
		if (name.startsWith("엘리트"))
			return get("elite");
		if (name.startsWith("보스"))
			return get("boss");
		if (name.equals("전사"))
			return get("warrior");
		if (name.equals("마법사"))
			return get("mage");
		if (name.equals("힐러"))
			return get("healer");
		if (name.equals("궁수"))
			return get("archer");
		return get("assassin");
	}
}