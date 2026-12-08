package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;

import service.GameService;
import service.MapInfo;
import service.NodeInfo;
import service.NodeType;

// 맵 화면: 왼쪽(1층)에서 오른쪽(5층)으로 노드 버튼을 배치하고 연결선을 그림
public class MapPanel extends JPanel {
	private static final int W = 84, H = 84; // 노드 버튼 크기

	private final MainFrame frame;
	private final GameService game;
	private final Map<Integer, Point> centers = new HashMap<>(); // 노드 id → 버튼 중심 좌표
	private MapInfo info;

	public MapPanel(MainFrame frame, GameService game) {
		this.frame = frame;
		this.game = game;
		setLayout(null); // 버튼 위치를 직접 지정
		setBackground(new Color(38, 44, 60));
	}

	// 맵 정보를 다시 받아서 버튼을 새로 배치
	public void refresh() {
		removeAll();
		centers.clear();
		info = game.getMap();
		List<Integer> selectable = game.getSelectableNodes();

		for (NodeInfo n : info.nodes) {
			int countInFloor = 0, indexInFloor = 0;
			for (NodeInfo m : info.nodes) {
				if (m.floor == n.floor) {
					if (m.id < n.id)
						indexInFloor++;
					countInFloor++;
				}
			}
			int x = 90 + n.floor * 190; // 층마다 오른쪽으로
			int y = 270 + (int) ((indexInFloor - (countInFloor - 1) / 2.0) * 150); // 층 안에서 위아래로
			centers.put(n.id, new Point(x + W / 2, y + H / 2));

			JButton b = new JButton();
			Image img = Images.forNode(n.type);
			if (img != null) { // 그림이 있으면 그림
				ImageIcon icon = new ImageIcon(img);
				b.setIcon(icon);
				b.setDisabledIcon(icon); // 못 가는 노드도 그림은 선명하게
			} else {
				b.setText(label(n)); // 시작 노드는 글자
			}
			b.setToolTipText(n.type.getKoreanName()); // 마우스 올리면 이름
			b.setBounds(x, y, W, H);
			b.setFont(new Font("Dialog", Font.BOLD, 15));
			b.setFocusPainted(false);
			b.setBackground(colorOf(n));
			b.setEnabled(selectable.contains(n.id)); // 갈 수 있는 노드만 클릭
			if (b.isEnabled())
				b.setBorder(BorderFactory.createLineBorder(Color.WHITE, 4)); // 갈 수 있는 노드 강조
			b.addActionListener(e -> frame.onNodeClicked(n.id));
			add(b);
		}
		revalidate();
		repaint();
	}

	private String label(NodeInfo n) {
		String text = n.type.getKoreanName();
		if (n.id == info.currentNodeId)
			return "▶ " + text; // 현재 위치
		return text;
	}

	private Color colorOf(NodeInfo n) {
		if (n.id == info.currentNodeId)
			return new Color(240, 200, 60); // 현재 위치
		if (n.cleared)
			return new Color(150, 150, 150); // 지나온 노드
		if (n.type == NodeType.ELITE)
			return new Color(230, 160, 90);
		if (n.type == NodeType.BOSS)
			return new Color(220, 90, 90);
		if (n.type == NodeType.SPECIAL)
			return new Color(150, 130, 230);
		return new Color(120, 190, 140); // 시작, 일반
	}

	// 버튼 뒤에 층 사이 연결선 그리기 (모든 노드가 다음 층 모든 노드와 연결)
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		if (info == null)
			return;
		Graphics2D g2 = (Graphics2D) g;
		g2.setStroke(new BasicStroke(2));
		g2.setColor(new Color(110, 120, 140));
		for (NodeInfo a : info.nodes) {
			for (NodeInfo b : info.nodes) {
				if (b.floor == a.floor + 1) {
					Point p = centers.get(a.id), q = centers.get(b.id);
					g2.drawLine(p.x, p.y, q.x, q.y);
				}
			}
		}
	}
}