package ui;

import java.awt.CardLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import service.ActionType;
import service.GameService;
import service.GameServiceImpl;
import service.JobType;
import service.NodeType;

// 프로그램 창: 화면 3개를 CardLayout으로 전환하고, 팝업 흐름을 담당
public class MainFrame extends JFrame {
	private final GameService game = new GameServiceImpl(); // 프론트엔드가 아는 건 GameService뿐
	private final CardLayout cards = new CardLayout();
	private final JPanel root = new JPanel(cards);
	private final MapPanel mapPanel;
	private final BattlePanel battlePanel;

	public MainFrame() {
		super("로그라이크RPG");
		mapPanel = new MapPanel(this, game);
		battlePanel = new BattlePanel(this, game);
		root.add(new MenuPanel(this), "menu");
		root.add(mapPanel, "map");
		root.add(battlePanel, "battle");
		add(root);
		setSize(1000, 680);
		setLocationRelativeTo(null); // 화면 가운데
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	}

	// ===== 화면 전환 =====
	public void showMenu() {
		cards.show(root, "menu");
	}

	public void showMap() {
		mapPanel.refresh();
		cards.show(root, "map");
	}

	public void startGame() {
		game.startNewGame();
		showMap();
	}

	// ===== 맵에서 노드를 눌렀을 때 =====
	public void onNodeClicked(int nodeId) {
		NodeType type = game.enterNode(nodeId);
		if (type == NodeType.START) {
			chooseJob("첫 번째 직업을 고르세요.");
			chooseJob("두 번째 직업을 고르세요.");
			showMap();
		} else if (type == NodeType.SPECIAL) {
			specialRoom();
			showMap();
		} else {
			battlePanel.start(); // 일반, 엘리트, 보스
			cards.show(root, "battle");
		}
	}

	// ===== 전투가 끝났을 때 (BattlePanel이 호출) =====
	public void onBattleEnd() {
		if (game.isGameOver()) {
			JOptionPane.showMessageDialog(this, "파티가 전멸했습니다.", "게임오버", JOptionPane.PLAIN_MESSAGE);
			showMenu();
		} else if (game.isGameClear()) {
			JOptionPane.showMessageDialog(this, "보스를 쓰러뜨렸습니다!", "게임 클리어", JOptionPane.PLAIN_MESSAGE);
			showMenu();
		} else {
			int pick = choose("승리! 보상을 고르세요.", "전투 보상", new String[] { "기본 공격 강화", "스킬 강화" });
			game.chooseReward(pick == 0 ? ActionType.ATTACK : ActionType.SKILL);
			showMap();
		}
	}

	// ===== 팝업들 =====

	// 버튼 여러 개 중 하나 고르기 (창을 닫으면 첫 번째로)
	private int choose(String message, String title, String[] options) {
		int r = JOptionPane.showOptionDialog(this, message, title, JOptionPane.DEFAULT_OPTION,
				JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
		return r < 0 ? 0 : r;
	}

	// 파티에 없는 직업 중 하나를 골라 추가
	private JobType chooseJob(String message) {
		List<JobType> jobs = game.getAvailableJobs();
		String[] names = new String[jobs.size()];
		for (int i = 0; i < jobs.size(); i++)
			names[i] = jobs.get(i).getKoreanName();
		JobType job = jobs.get(choose(message, "직업 선택", names));
		game.addCharacter(job);
		return job;
	}

	// 특수방: 4가지 중 선택 → 효과 → 확인 팝업
	private void specialRoom() {
		List<String> options = new ArrayList<>();
		if (!game.getAvailableJobs().isEmpty())
			options.add("동료 추가"); // 5직업 다 있으면 빠짐
		options.add("능력 강화");
		options.add("코인 강화");
		options.add("전체 회복");

		String pick = options.get(choose("특수방입니다. 하나를 고르세요.", "특수방", options.toArray(new String[0])));
		String result;
		if (pick.equals("동료 추가")) {
			result = chooseJob("추가할 동료를 고르세요.").getKoreanName() + "이(가) 파티에 합류했습니다.";
		} else if (pick.equals("능력 강화")) {
			int s = choose("무엇을 강화할까요?", "능력 강화", new String[] { "기본 공격", "스킬" });
			game.enhance(s == 0 ? ActionType.ATTACK : ActionType.SKILL);
			result = "살아 있는 파티원의 " + (s == 0 ? "기본 공격" : "스킬") + "이 1.2배가 되었습니다.";
		} else if (pick.equals("코인 강화")) {
			game.increaseCoinRate();
			result = "코인토스 성공 확률이 20% 올랐습니다. (최대 90%)";
		} else {
			game.fullHeal();
			result = "모든 파티원이 완전히 회복되었습니다.";
		}
		JOptionPane.showMessageDialog(this, result, "특수방", JOptionPane.PLAIN_MESSAGE);
	}

	public static void main(String[] args) {
		UIManager.put("Button.disabledText", new ColorUIResource(60, 60, 60)); // 비활성 버튼 글자 잘 보이게
		SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
	}
}