//==============================================================================
//
// Uno Card Game 4 Droid
// Author: Hikari Toyama
// Compile Environment: Android Studio Rabbit 3
// COPYRIGHT HIKARI TOYAMA, 1992-2027. ALL RIGHTS RESERVED.
//
//==============================================================================

package com.github.hikari_toyama.uno.core;

import java.util.Locale;

public interface I18N {
    /**
     * Access I18N.EN_US to get English string resources.
     */
    I18N EN_US = new I18N_en_US();

    /**
     * I18N.JA_JP にアクセスし、日本語の文字列リソースを取得します。
     */
    I18N JA_JP = new I18N_ja_JP();

    /**
     * 访问 I18N.ZH_CN 以获取简体中文字符串资源。
     */
    I18N ZH_CN = new I18N_zh_CN();

    String act_drawCard(int i, String s);

    String act_drawCardCount(int i1, int i2);

    String act_pass(int i);

    String act_playCard(int i, String s);

    String act_playDraw2(int i1, int i2, int i3);

    String act_playRev(int i);

    String act_playSkip(int i1, int i2);

    String act_playWild(int i1, int i2);

    String act_playWildDraw4(int i1, int i2);

    String ask_challenge(int i1, int i2);

    String ask_color();

    String ask_keep_play();

    String ask_target();

    String btn_ask(boolean active);

    String btn_auto();

    String btn_keep(boolean active);

    String btn_play(boolean active);

    String btn_settings(boolean active);

    String info_0_rotate();

    String info_7_swap(int i1, int i2);

    String info_cannotDraw(int i1, int i2);

    String info_cannotPlay(String s);

    String info_challenge(int i1, int i2, int i3);

    String info_challengeFailure(int i);

    String info_challengeSuccess(int i);

    String info_clickAgainToPlay(String s);

    String info_dirChanged();

    String info_gameOver(int i1, int i2);

    String info_ready();

    String info_ruleSettings();

    String info_skipped(int i);

    String info_welcome();

    String info_yourTurn();

    String info_yourTurn_stack(int i1, int i2);

    String label_bgm();

    String label_forcePlay();

    String label_gameMode(int i);

    String label_initialCards(int i);

    default String label_leftArrow() {
        return "[Y]＜－";
    }

    String label_level(int i);

    String label_no();

    String label_remain_used(int i1, int i2);

    default String label_rightArrow() {
        return "[Y]＋＞";
    }

    String label_score();

    String label_snd();

    String label_speed();

    String label_stackRule(int i);

    String label_weak(int i1, int i2, int i3, int i4);

    String label_yes();
}

class I18N_en_US implements I18N {
    static final String[] C = {"", "[R]RED", "[B]BLUE", "[G]GREEN", "[Y]YELLOW"};
    static final String[] P = {"YOU", "WEST", "NORTH", "EAST"};

    static String c(int i) {
        return 0 <= i && i < 5 ? C[i] : "????";
    }

    static String p(int i) {
        return 0 <= i && i < 4 ? P[i] : "????";
    }

    static String format(String s, Object... args) {
        return String.format(Locale.US, s, args);
    }

    @Override
    public String act_drawCard(int i, String s) {
        return format("%s: Draw %s", p(i), s);
    }

    @Override
    public String act_drawCardCount(int i1, int i2) {
        return i2 == 1
                ? format("%s: Draw a card", p(i1))
                : format("%s: Draw %d cards", p(i1), i2);
    }

    @Override
    public String act_pass(int i) {
        return format("%s: Pass", p(i));
    }

    @Override
    public String act_playCard(int i, String s) {
        return format("%s: %s", p(i), s);
    }

    @Override
    public String act_playDraw2(int i1, int i2, int i3) {
        return format("%s: Let %s draw %d cards", p(i1), p(i2), i3);
    }

    @Override
    public String act_playRev(int i) {
        return format("%s: Change direction", p(i));
    }

    @Override
    public String act_playSkip(int i1, int i2) {
        return i2 == 0
                ? format("%s: Skip your turn", p(i1))
                : format("%s: Skip %s's turn", p(i1), p(i2));
    }

    @Override
    public String act_playWild(int i1, int i2) {
        return format("%s: Change color to %s", p(i1), c(i2));
    }

    @Override
    public String act_playWildDraw4(int i1, int i2) {
        return format("%s: Change color & let %s draw 4", p(i1), p(i2));
    }

    @Override
    public String ask_challenge(int i1, int i2) {
        return format("^ Do you think %s still has %s?", p(i1), c(i2));
    }

    @Override
    public String ask_color() {
        return "^ Specify the following legal color";
    }

    @Override
    public String ask_keep_play() {
        return "^ Play the drawn card?";
    }

    @Override
    public String ask_target() {
        return "^ Specify the target to swap hand cards with";
    }

    @Override
    public String btn_ask(boolean active) {
        return active ? "[Y]<ASK>" : "<ASK>";
    }

    @Override
    public String btn_auto() {
        return "<AUTO>";
    }

    @Override
    public String btn_keep(boolean active) {
        return active ? "[R]<KEEP>" : "<KEEP>";
    }

    @Override
    public String btn_play(boolean active) {
        return active ? "[G]<PLAY>" : "<PLAY>";
    }

    @Override
    public String btn_settings(boolean active) {
        return active ? "[Y]<SETTINGS>" : "<SETTINGS>";
    }

    @Override
    public String info_0_rotate() {
        return "Hand cards transferred to next";
    }

    @Override
    public String info_7_swap(int i1, int i2) {
        return format("%s swapped hand cards with %s", p(i1), p(i2));
    }

    @Override
    public String info_cannotDraw(int i1, int i2) {
        return format("%s cannot hold more than %d cards", p(i1), i2);
    }

    @Override
    public String info_cannotPlay(String s) {
        return format("Cannot play %s", s);
    }

    @Override
    public String info_challenge(int i1, int i2, int i3) {
        return format("%s doubted that %s still %s %s",
                p(i1), p(i2), (i2 == 0 ? "have" : "has"), c(i3));
    }

    @Override
    public String info_challengeFailure(int i) {
        return format("Challenge failure, %s %s 6 cards",
                p(i), (i == 0 ? "draw" : "draws"));
    }

    @Override
    public String info_challengeSuccess(int i) {
        return format("Challenge success, %s %s 4 cards",
                p(i), (i == 0 ? "draw" : "draws"));
    }

    @Override
    public String info_clickAgainToPlay(String s) {
        return format("Click again to play %s", s);
    }

    @Override
    public String info_dirChanged() {
        return "Direction changed";
    }

    @Override
    public String info_gameOver(int i1, int i2) {
        return format("Score: %d%s(%+d)[W]. Click UNO to restart",
                i1, (i2 < 0 ? "[R]" : "[G]"), i2);
    }

    @Override
    public String info_ready() {
        return "GET READY";
    }

    @Override
    public String info_ruleSettings() {
        return "RULE SETTINGS";
    }

    @Override
    public String info_skipped(int i) {
        return format("%s: Skipped", p(i));
    }

    @Override
    public String info_welcome() {
        return "WELCOME TO UNO! CLICK UNO TO START";
    }

    @Override
    public String info_yourTurn() {
        return "Select a card to play, or draw a card from deck";
    }

    @Override
    public String info_yourTurn_stack(int i1, int i2) {
        return format("Stack a %s card, or draw %d cards",
                (i2 == 1 ? "+2" : "+2/+4"), i1);
    }

    @Override
    public String label_bgm() {
        return "BGM";
    }

    @Override
    public String label_forcePlay() {
        return "When you draw a playable card:";
    }

    @Override
    public String label_gameMode(int i) {
        return i == 0
                ? "Mode: Normal"
                : i == 1
                ? "Mode:   2vs2"
                : "Mode:    7-0";
    }

    @Override
    public String label_initialCards(int i) {
        return format("Initial cards: %02d", i);
    }

    @Override
    public String label_level(int i) {
        return i == 0 ? "Level:  EASY" : "Level:  HARD";
    }

    @Override
    public String label_no() {
        return "NO";
    }

    @Override
    public String label_remain_used(int i1, int i2) {
        return format("[Y]R%d[W]/[G]U%d", i1, i2);
    }

    @Override
    public String label_score() {
        return "SCORE";
    }

    @Override
    public String label_snd() {
        return "SND";
    }

    @Override
    public String label_speed() {
        return "SPEED";
    }

    @Override
    public String label_stackRule(int i) {
        return i == 0
                ? "Stackable cards: NONE"
                : i == 1
                ? "Stackable cards:   +2"
                : "Stackable cards: +2+4";
    }

    @Override
    public String label_weak(int n, int e, int w, int s) {
        return format("WEAK:[%c]N[%c]E[%c]W[%c]S",
                (0 <= n && n < 5 ? "WRBGY".charAt(n) : 'W'),
                (0 <= e && e < 5 ? "WRBGY".charAt(e) : 'W'),
                (0 <= w && w < 5 ? "WRBGY".charAt(w) : 'W'),
                (0 <= s && s < 5 ? "WRBGY".charAt(s) : 'W'));
    }

    @Override
    public String label_yes() {
        return "YES";
    }
}

class I18N_ja_JP implements I18N {
    static final String[] C = {"", "[R]赤色", "[B]青色", "[G]緑色", "[Y]黄色"};
    static final String[] S = {"あなた", "西", "北", "東"};

    static String c(int i) {
        return 0 <= i && i < 5 ? C[i] : "????";
    }

    static String p(int i) {
        return 0 <= i && i < 4 ? S[i] : "????";
    }

    static String format(String s, Object... args) {
        return String.format(Locale.JAPAN, s, args);
    }

    @Override
    public String act_drawCard(int i, String s) {
        return format("%s: %s[W] を引く", p(i), s);
    }

    @Override
    public String act_drawCardCount(int i1, int i2) {
        return format("%s: 手札を %d 枚引く", p(i1), i2);
    }

    @Override
    public String act_pass(int i) {
        return format("%s: パス", p(i));
    }

    @Override
    public String act_playCard(int i, String s) {
        return format("%s: %s", p(i), s);
    }

    @Override
    public String act_playDraw2(int i1, int i2, int i3) {
        return format("%s: %sに手札を %d 枚引かせる", p(i1), p(i2), i3);
    }

    @Override
    public String act_playRev(int i) {
        return format("%s: 方向を変える", p(i));
    }

    @Override
    public String act_playSkip(int i1, int i2) {
        return format("%s: %sの番をスキップ", p(i1), p(i2));
    }

    @Override
    public String act_playWild(int i1, int i2) {
        return format("%s: 次の色を%s[W]に変える", p(i1), c(i2));
    }

    @Override
    public String act_playWildDraw4(int i1, int i2) {
        return format("%s: 色を変更 & %sに手札を 4 枚引かせる", p(i1), p(i2));
    }

    @Override
    public String ask_challenge(int i1, int i2) {
        return format("^ %sの方は%sの手札[W]を持っていると思いますか?", p(i1), c(i2));
    }

    @Override
    public String ask_color() {
        return "^ 次の色を指定してください";
    }

    @Override
    public String ask_keep_play() {
        return "^ 今すぐ引いたカードを出しますか?";
    }

    @Override
    public String ask_target() {
        return "^ 手札を交換する相手を指定してください";
    }

    @Override
    public String btn_ask(boolean active) {
        return active ? "[Y]<任意>" : "<任意>";
    }

    @Override
    public String btn_auto() {
        return "<自動>";
    }

    @Override
    public String btn_keep(boolean active) {
        return active ? "[R]<保留>" : "<保留>";
    }

    @Override
    public String btn_play(boolean active) {
        return active ? "[G]<出す>" : "<出す>";
    }

    @Override
    public String btn_settings(boolean active) {
        return active ? "[Y]<設定>" : "<設定>";
    }

    @Override
    public String info_0_rotate() {
        return "手札を次の方に転送しました";
    }

    @Override
    public String info_7_swap(int i1, int i2) {
        return format("%sは%sと手札を交換しました", p(i1), p(i2));
    }

    @Override
    public String info_cannotDraw(int i1, int i2) {
        return format("%sは手札を %d 枚以上持てません", p(i1), i2);
    }

    @Override
    public String info_cannotPlay(String s) {
        return format("%s[W] を出すことはできません", s);
    }

    @Override
    public String info_challenge(int i1, int i2, int i3) {
        return format("%sは%sが%sの手札[W]を持っていると思う", p(i1), p(i2), c(i3));
    }

    @Override
    public String info_challengeFailure(int i) {
        return format("チャレンジ失敗、%sは手札を 6 枚引く", p(i));
    }

    @Override
    public String info_challengeSuccess(int i) {
        return format("チャレンジ成功、%sは手札を 4 枚引く", p(i));
    }

    @Override
    public String info_clickAgainToPlay(String s) {
        return format("もう一度クリックして %s[W] を出す", s);
    }

    @Override
    public String info_dirChanged() {
        return "方向が変わりました";
    }

    @Override
    public String info_gameOver(int i1, int i2) {
        return format("スコア：%d%s(%+d)[W]. UNO をクリックして再開",
                i1, (i2 < 0 ? "[R]" : "[G]"), i2);
    }

    @Override
    public String info_ready() {
        return "準備完了";
    }

    @Override
    public String info_ruleSettings() {
        return "ルール設定";
    }

    @Override
    public String info_skipped(int i) {
        return format("%sの番はスキップされました", p(i));
    }

    @Override
    public String info_welcome() {
        return "ウノへようこそ! UNO をクリックしてゲームスタート";
    }

    @Override
    public String info_yourTurn() {
        return "手札を一枚出すか、デッキから手札を一枚引いてください";
    }

    @Override
    public String info_yourTurn_stack(int i1, int i2) {
        return format("%s を一枚重ねるか、デッキから手札を %d 枚引いてください",
                (i2 == 1 ? "+2" : "+2/+4"), i1);
    }

    @Override
    public String label_bgm() {
        return "音楽";
    }

    @Override
    public String label_forcePlay() {
        return "出せる手札を引いた時:";
    }

    @Override
    public String label_gameMode(int i) {
        return i == 0
                ? "遊び方: 一般"
                : i == 1
                ? "遊び方: 2vs2"
                : "遊び方:  7-0";
    }

    @Override
    public String label_initialCards(int i) {
        return format("最初の手札数: %02d", i);
    }

    @Override
    public String label_level(int i) {
        return i == 0 ? "難易度: 簡単" : "難易度: 困難";
    }

    @Override
    public String label_no() {
        return "いいえ";
    }

    @Override
    public String label_remain_used(int i1, int i2) {
        return format("[Y]残%d[G]使%d", i1, i2);
    }

    @Override
    public String label_score() {
        return "スコア";
    }

    @Override
    public String label_snd() {
        return "音声";
    }

    @Override
    public String label_speed() {
        return "速さ";
    }

    @Override
    public String label_stackRule(int i) {
        return i == 0
                ? "積み重ね: 　　不可"
                : i == 1
                ? "積み重ね: ＋２のみ"
                : "積み重ね: ＋２＋４";
    }

    @Override
    public String label_weak(int n, int e, int w, int s) {
        return format("弱色:[%c]N[%c]E[%c]W[%c]S",
                (0 <= n && n < 5 ? "WRBGY".charAt(n) : 'W'),
                (0 <= e && e < 5 ? "WRBGY".charAt(e) : 'W'),
                (0 <= w && w < 5 ? "WRBGY".charAt(w) : 'W'),
                (0 <= s && s < 5 ? "WRBGY".charAt(s) : 'W'));
    }

    @Override
    public String label_yes() {
        return "はい";
    }
}

class I18N_zh_CN implements I18N {
    static final String[] C = {"", "[R]红色", "[B]蓝色", "[G]绿色", "[Y]黄色"};
    static final String[] P = {"你", "西家", "北家", "东家"};

    static String c(int i) {
        return 0 <= i && i < 5 ? C[i] : "????";
    }

    static String p(int i) {
        return 0 <= i && i < 4 ? P[i] : "????";
    }

    static String format(String s, Object... args) {
        return String.format(Locale.CHINA, s, args);
    }

    @Override
    public String act_drawCard(int i, String s) {
        return format("%s: 摸到 %s", p(i), s);
    }

    @Override
    public String act_drawCardCount(int i1, int i2) {
        return format("%s: 摸 %d 张牌", p(i1), i2);
    }

    @Override
    public String act_pass(int i) {
        return format("%s: 过牌", p(i));
    }

    @Override
    public String act_playCard(int i, String s) {
        return format("%s: %s", p(i), s);
    }

    @Override
    public String act_playDraw2(int i1, int i2, int i3) {
        return format("%s: 令%s摸 %d 张牌", p(i1), p(i2), i3);
    }

    @Override
    public String act_playRev(int i) {
        return format("%s: 改变方向", p(i));
    }

    @Override
    public String act_playSkip(int i1, int i2) {
        return format("%s: 跳过%s的回合", p(i1), p(i2));
    }

    @Override
    public String act_playWild(int i1, int i2) {
        return format("%s: 将接下来的合法颜色改为%s", p(i1), c(i2));
    }

    @Override
    public String act_playWildDraw4(int i1, int i2) {
        return format("%s: 变色 & 令%s摸 4 张牌", p(i1), p(i2));
    }

    @Override
    public String ask_challenge(int i1, int i2) {
        return format("^ 你是否认为%s仍有%s牌?", p(i1), c(i2));
    }

    @Override
    public String ask_color() {
        return "^ 指定接下来的合法颜色";
    }

    @Override
    public String ask_keep_play() {
        return "^ 是否打出摸到的牌?";
    }

    @Override
    public String ask_target() {
        return "^ 指定换牌目标";
    }

    @Override
    public String btn_ask(boolean active) {
        return active ? "[Y]<询问>" : "<询问>";
    }

    @Override
    public String btn_auto() {
        return "<托管>";
    }

    @Override
    public String btn_keep(boolean active) {
        return active ? "[R]<保留>" : "<保留>";
    }

    @Override
    public String btn_play(boolean active) {
        return active ? "[G]<打出>" : "<打出>";
    }

    @Override
    public String btn_settings(boolean active) {
        return active ? "[Y]<设置>" : "<设置>";
    }

    @Override
    public String info_0_rotate() {
        return "所有人将牌传给下家";
    }

    @Override
    public String info_7_swap(int i1, int i2) {
        return format("%s和%s换牌", p(i1), p(i2));
    }

    @Override
    public String info_cannotDraw(int i1, int i2) {
        return format("%s最多保留 %d 张牌", p(i1), i2);
    }

    @Override
    public String info_cannotPlay(String s) {
        return format("无法打出 %s", s);
    }

    @Override
    public String info_challenge(int i1, int i2, int i3) {
        return format("%s认为%s仍有%s牌", p(i1), p(i2), c(i3));
    }

    @Override
    public String info_challengeFailure(int i) {
        return format("挑战失败, %s摸 6 张牌", p(i));
    }

    @Override
    public String info_challengeSuccess(int i) {
        return format("挑战成功, %s摸 4 张牌", p(i));
    }

    @Override
    public String info_clickAgainToPlay(String s) {
        return format("再次点击以打出 %s", s);
    }

    @Override
    public String info_dirChanged() {
        return "方向已改变";
    }

    @Override
    public String info_gameOver(int i1, int i2) {
        return format("你的分数为 %d%s(%+d)[W], 点击 UNO 重新开始游戏",
                i1, (i2 < 0 ? "[G]" : "[R]"), i2);
    }

    @Override
    public String info_ready() {
        return "准备";
    }

    @Override
    public String info_ruleSettings() {
        return "规则设置";
    }

    @Override
    public String info_skipped(int i) {
        return format("%s: 被跳过", p(i));
    }

    @Override
    public String info_welcome() {
        return "欢迎来到优诺! 点击 UNO 开始游戏";
    }

    @Override
    public String info_yourTurn() {
        return "选择一张牌打出, 或从发牌堆摸一张牌";
    }

    @Override
    public String info_yourTurn_stack(int i1, int i2) {
        return format("叠加一张 %s, 或从发牌堆摸 %d 张牌",
                (i2 == 1 ? "+2" : "+2/+4"), i1);
    }

    @Override
    public String label_bgm() {
        return "音乐";
    }

    @Override
    public String label_forcePlay() {
        return "摸到可出的牌时, 是否打出:";
    }

    @Override
    public String label_gameMode(int i) {
        return i == 0
                ? "玩法: 通常"
                : i == 1
                ? "玩法: 2vs2"
                : "玩法:  7-0";
    }

    @Override
    public String label_initialCards(int i) {
        return format("发牌张数: %02d", i);
    }

    @Override
    public String label_level(int i) {
        return i == 0 ? "难度: 简单" : "难度: 困难";
    }

    @Override
    public String label_no() {
        return "否";
    }

    @Override
    public String label_remain_used(int i1, int i2) {
        return format("[Y]剩%d[G]用%d", i1, i2);
    }

    @Override
    public String label_score() {
        return "分数";
    }

    @Override
    public String label_snd() {
        return "音效";
    }

    @Override
    public String label_speed() {
        return "速度";
    }

    @Override
    public String label_stackRule(int i) {
        return i == 0
                ? "允许叠牌: 　不允许"
                : i == 1
                ? "允许叠牌: 只有＋２"
                : "允许叠牌: ＋２＋４";
    }

    @Override
    public String label_weak(int n, int e, int w, int s) {
        return format("弱色:[%c]N[%c]E[%c]W[%c]S",
                (0 <= n && n < 5 ? "WRBGY".charAt(n) : 'W'),
                (0 <= e && e < 5 ? "WRBGY".charAt(e) : 'W'),
                (0 <= w && w < 5 ? "WRBGY".charAt(w) : 'W'),
                (0 <= s && s < 5 ? "WRBGY".charAt(s) : 'W'));
    }

    @Override
    public String label_yes() {
        return "是";
    }
}

// E.O.F
