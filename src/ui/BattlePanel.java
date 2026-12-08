package ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;
import service.ActionType;
import service.BattleEvent;
import service.BattleState;
import service.CharacterInfo;
import service.EventType;
import service.GameService;

// 전투 화면: 위 정보줄, 가운데 캐릭터, 아래 버튼과 로그
public class BattlePanel extends JPanel {
	private final MainFrame frame;
	private final GameService game;

	private final JLabel infoLabel = new JLabel();
	private final Arena arena = new Arena();
	private final JButton attackBtn = new JButton("기본 공격");
	private final JButton skillBtn = new JButton("스킬");
	private final JTextArea log = new JTextArea(6, 40);

	private BattleState state;
	private final Map<String, Integer> shownHp = new HashMap<>(); // 이벤트 재생 중 화면에 보이는 HP
	private String shakeName; // 지금 흔들리는 캐릭터
	private int shakeOffset;

	public BattlePanel(MainFrame frame, GameService game) {
		this.frame = frame;
		this.game = game;
		setLayout(new BorderLayout());

		infoLabel.setFont(new Font("Dialog", Font.BOLD, 18));
		infoLabel.setForeground(Color.WHITE);
		JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
		top.setBackground(new Color(30, 34, 48));
		top.add(infoLabel);

		for (JButton b : new JButton[] { attackBtn, skillBtn }) {
			b.setFont(new Font("Dialog", Font.BOLD, 18));
			b.setPreferredSize(new Dimension(160, 50));
		}
		attackBtn.addActionListener(e -> onAction(ActionType.ATTACK));
		skillBtn.addActionListener(e -> onAction(ActionType.SKILL));
		JPanel buttons = new JPanel();
		buttons.add(attackBtn);
		buttons.add(skillBtn);

		log.setEditable(false);
		log.setFont(new Font("Dialog", Font.PLAIN, 14));
		JPanel bottom = new JPanel(new BorderLayout());
		bottom.add(buttons, BorderLayout.NORTH);
		bottom.add(new JScrollPane(log), BorderLayout.CENTER);

		add(top, BorderLayout.NORTH);
		add(arena, BorderLayout.CENTER);
		add(bottom, BorderLayout.SOUTH);
	}

	// 전투 시작: 상태 받아오기, 로그 비우기
	public void start() {
		log.setText("");
		loadState();
		log.append("전투 시작!\n");
		updateControls(true);
	}

	// 백엔드에서 최신 상태를 받아와 화면 HP를 맞춤
	private void loadState() {
		state = game.getBattleState();
		shownHp.clear();
		for (CharacterInfo c : state.party)
			shownHp.put(c.name, c.hp);
		for (CharacterInfo c : state.enemies)
			shownHp.put(c.name, c.hp);
		arena.repaint();
	}

	// 정보줄과 버튼 상태 갱신
	private void updateControls(boolean enable) {
		CharacterInfo actor = state.party.get(state.currentActor);
		infoLabel
				.setText("라운드 " + state.round + "   |   코인 성공 확률 " + state.coinRate + "%   |   " + actor.name + "의 차례");
		skillBtn.setText("스킬 (MP " + actor.skillCost + ")");
		attackBtn.setEnabled(enable);
		skillBtn.setEnabled(enable && actor.mp >= actor.skillCost); // MP 부족하면 비활성화
	}

	// 버튼 클릭 → 백엔드 act() → 이벤트 재생
	private void onAction(ActionType action) {
		updateControls(false); // 재생 중엔 버튼 잠금
		List<BattleEvent> events = game.act(action);
		playEvents(events, 0);
	}

	// 이벤트를 0.6초 간격으로 하나씩 재생
	private void playEvents(List<BattleEvent> events, int index) {
		if (index >= events.size()) {
			loadState(); // 재생 끝: 실제 상태로 맞춤
			if (game.isBattleOver()) {
				Timer t = new Timer(500, e -> frame.onBattleEnd());
				t.setRepeats(false);
				t.start();
			} else {
				updateControls(true);
			}
			return;
		}
		BattleEvent e = events.get(index);
		log.append(e + "\n");
		log.setCaretPosition(log.getDocument().getLength()); // 로그 맨 아래로

		if (e.type == EventType.HEAL) {
			shownHp.merge(e.target, e.amount, Integer::sum);
		} else if (e.type != EventType.COIN && !e.dodged) {
			shownHp.merge(e.target, -e.amount, Integer::sum);
			shake(e.target);
		}
		arena.repaint();

		Timer next = new Timer(600, ev -> playEvents(events, index + 1));
		next.setRepeats(false);
		next.start();
	}

	// 맞은 캐릭터 좌우로 흔들기
	private void shake(String name) {
		int[] offsets = { -12, 12, -9, 9, -5, 5, 0 };
		int[] i = { 0 };
		shakeName = name;
		Timer t = new Timer(35, null);
		t.addActionListener(ev -> {
			shakeOffset = offsets[i[0]++];
			arena.repaint();
			if (i[0] == offsets.length) {
				t.stop();
				shakeName = null;
			}
		});
		t.start();
	}

	// 캐릭터를 그리는 가운데 영역
	private class Arena extends JPanel {
		Arena() {
			setBackground(new Color(52, 60, 80));
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			if (state == null)
				return;
			Graphics2D g2 = (Graphics2D) g;
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			for (int i = 0; i < state.party.size(); i++) {
				drawCard(g2, state.party.get(i), 40, 15 + i * 72, i == state.currentActor);
			}
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR); // 픽셀
																														// 그림
																														// 선명하게
			int n = state.enemies.size();
			for (int i = 0; i < n; i++) {
				drawEnemy(g2, state.enemies.get(i), getWidth() - 40 - (n - i) * 170, 40);
			}
		}

		// 파티원 카드: 직업 그림, 이름, HP 바, MP 바
		private void drawCard(Graphics2D g, CharacterInfo c, int x, int y, boolean current) {
			int hp = Math.max(0, shownHp.getOrDefault(c.name, c.hp));
			boolean alive = hp > 0;
			if (c.name.equals(shakeName))
				x += shakeOffset;

			g.setColor(alive ? new Color(240, 240, 235) : new Color(120, 120, 120));
			g.fillRoundRect(x, y, 280, 62, 14, 14);
			if (current) { // 현재 차례 강조
				g.setColor(new Color(240, 200, 60));
				g.setStroke(new BasicStroke(4));
				g.drawRoundRect(x, y, 280, 62, 14, 14);
			}
			g.drawImage(Images.forCharacter(c.name), x + 8, y + 7, 48, 48, null); // 직업 그림

			g.setColor(new Color(30, 30, 30));
			g.setFont(new Font("Dialog", Font.BOLD, 16));
			g.drawString(c.name + (alive ? "" : " (쓰러짐)"), x + 64, y + 22);
			g.setFont(new Font("Dialog", Font.PLAIN, 13));
			g.drawString("HP " + hp + "/" + c.maxHp, x + 180, y + 22);

			bar(g, x + 64, y + 32, 204, hp, c.maxHp, new Color(220, 70, 70));
			bar(g, x + 64, y + 46, 204, c.mp, c.maxMp, new Color(70, 130, 230));
		}

		// 적: 큰 그림 + 아래에 이름, HP 바 (쓰러지면 그림 숨김)
		private void drawEnemy(Graphics2D g, CharacterInfo c, int x, int y) {
			int hp = Math.max(0, shownHp.getOrDefault(c.name, c.hp));
			if (c.name.equals(shakeName))
				x += shakeOffset;
			if (hp > 0)
				g.drawImage(Images.forCharacter(c.name), x + 10, y, 128, 128, null);

			g.setColor(Color.WHITE);
			g.setFont(new Font("Dialog", Font.BOLD, 15));
			g.drawString(c.name + (hp > 0 ? "" : " (쓰러짐)"), x + 10, y + 150);
			g.setFont(new Font("Dialog", Font.PLAIN, 13));
			g.drawString("HP " + hp + "/" + c.maxHp, x + 10, y + 168);
			bar(g, x + 10, y + 176, 128, hp, c.maxHp, new Color(220, 70, 70));
		}

		private void bar(Graphics2D g, int x, int y, int w, int value, int max, Color color) {
			g.setColor(new Color(200, 200, 200));
			g.fillRect(x, y, w, 9);
			g.setColor(color);
			g.fillRect(x, y, max == 0 ? 0 : w * value / max, 9);
		}
	}
}