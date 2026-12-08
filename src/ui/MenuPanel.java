package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// 메인 메뉴: 제목 + [게임 시작] [종료]
public class MenuPanel extends JPanel {
	public MenuPanel(MainFrame frame) {
		setLayout(new GridBagLayout()); // 가운데 정렬용
		setBackground(new Color(30, 34, 48));

		JPanel box = new JPanel(new GridLayout(3, 1, 0, 20));
		box.setOpaque(false);

		JLabel title = new JLabel("로그라이크RPG", SwingConstants.CENTER);
		title.setFont(new Font("Dialog", Font.BOLD, 48));
		title.setForeground(new Color(240, 220, 140));

		JButton start = new JButton("게임 시작");
		JButton exit = new JButton("종료");
		for (JButton b : new JButton[] { start, exit }) {
			b.setFont(new Font("Dialog", Font.BOLD, 22));
			b.setBorder(BorderFactory.createEmptyBorder(12, 60, 12, 60));
		}
		start.addActionListener(e -> frame.startGame());
		exit.addActionListener(e -> System.exit(0));

		box.add(title);
		box.add(start);
		box.add(exit);
		add(box);
	}
}