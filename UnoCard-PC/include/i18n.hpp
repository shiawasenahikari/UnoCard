////////////////////////////////////////////////////////////////////////////////
//
// Uno Card Game 4 PC
// Author: Hikari Toyama
// Compile Environment: Qt 5 with Qt Creator
// COPYRIGHT HIKARI TOYAMA, 1992-2027. ALL RIGHTS RESERVED.
//
////////////////////////////////////////////////////////////////////////////////

#ifndef __I18N_HPP_494649FDFA62B3C015120BCB9BE17613__
#define __I18N_HPP_494649FDFA62B3C015120BCB9BE17613__

#include <cstdio>

typedef const char* String;

class I18N {
public:
    virtual String act_drawCard(int, String) = 0;
    virtual String act_drawCardCount(int, int) = 0;
    virtual String act_pass(int) = 0;
    virtual String act_playCard(int, String) = 0;
    virtual String act_playDraw2(int, int, int) = 0;
    virtual String act_playRev(int) = 0;
    virtual String act_playSkip(int, int) = 0;
    virtual String act_playWild(int, int) = 0;
    virtual String act_playWildDraw4(int, int) = 0;
    virtual String ask_challenge(int, int) = 0;
    virtual String ask_color() = 0;
    virtual String ask_keep_play() = 0;
    virtual String ask_target() = 0;
    virtual String btn_ask(bool) = 0;
    virtual String btn_auto() = 0;
    virtual String btn_keep(bool) = 0;
    virtual String btn_play(bool) = 0;
    virtual String btn_settings(bool) = 0;
    virtual String info_0_rotate() = 0;
    virtual String info_7_swap(int, int) = 0;
    virtual String info_cannotDraw(int, int) = 0;
    virtual String info_cannotPlay(String) = 0;
    virtual String info_challenge(int, int, int) = 0;
    virtual String info_challengeFailure(int) = 0;
    virtual String info_challengeSuccess(int) = 0;
    virtual String info_clickAgainToPlay(String) = 0;
    virtual String info_dirChanged() = 0;
    virtual String info_gameOver(int, int) = 0;
    virtual String info_ready() = 0;
    virtual String info_ruleSettings() = 0;
    virtual String info_skipped(int) = 0;
    virtual String info_welcome() = 0;
    virtual String info_yourTurn() = 0;
    virtual String info_yourTurn_stack(int, int) = 0;
    virtual String label_bgm() = 0;
    virtual String label_forcePlay() = 0;
    virtual String label_gameMode(int) = 0;
    virtual String label_initialCards(int) = 0;
    virtual String label_leftArrow() = 0;
    virtual String label_level(int) = 0;
    virtual String label_no() = 0;
    virtual String label_remain_used(int, int) = 0;
    virtual String label_rightArrow() = 0;
    virtual String label_score() = 0;
    virtual String label_snd() = 0;
    virtual String label_speed() = 0;
    virtual String label_stackRule(int) = 0;
    virtual String label_weak(int, int, int, int) = 0;
    virtual String label_yes() = 0;
};

class I18N_en_US : public I18N {
private:
    char t[128] = "";

    inline static String c(int i) {
        static String S[] = { "", "[R]RED", "[B]BLUE", "[G]GREEN", "[Y]YELLOW" };
        return 0 <= i && i < 5 ? S[i] : "????";
    }

    inline static String p(int i) {
        static String S[] = { "YOU", "WEST", "NORTH", "EAST" };
        return 0 <= i && i < 4 ? S[i] : "????";
    }

public:
    inline String act_drawCard(int i, String s) {
        snprintf(t, sizeof(t), "%s: Draw %s", p(i), s);
        return t;
    }

    inline String act_drawCardCount(int i1, int i2) {
        i2 == 1
            ? snprintf(t, sizeof(t), "%s: Draw a card", p(i1))
            : snprintf(t, sizeof(t), "%s: Draw %d cards", p(i1), i2);
        return t;
    }

    inline String act_pass(int i) {
        snprintf(t, sizeof(t), "%s: Pass", p(i));
        return t;
    }

    inline String act_playCard(int i, String s) {
        snprintf(t, sizeof(t), "%s: %s", p(i), s);
        return t;
    }

    inline String act_playDraw2(int i1, int i2, int i3) {
        snprintf(t, sizeof(t), "%s: Let %s draw %d cards", p(i1), p(i2), i3);
        return t;
    }

    inline String act_playRev(int i) {
        snprintf(t, sizeof(t), "%s: Change direction", p(i));
        return t;
    }

    inline String act_playSkip(int i1, int i2) {
        i2 == 0
            ? snprintf(t, sizeof(t), "%s: Skip your turn", p(i1))
            : snprintf(t, sizeof(t), "%s: Skip %s's turn", p(i1), p(i2));
        return t;
    }

    inline String act_playWild(int i1, int i2) {
        snprintf(t, sizeof(t), "%s: Change color to %s", p(i1), c(i2));
        return t;
    }

    inline String act_playWildDraw4(int i1, int i2) {
        snprintf(t, sizeof(t), "%s: Change color & let %s draw 4", p(i1), p(i2));
        return t;
    }

    inline String ask_challenge(int i1, int i2) {
        snprintf(t, sizeof(t), "^ Do you think %s still has %s?", p(i1), c(i2));
        return t;
    }

    inline String ask_color() {
        return "^ Specify the following legal color";
    }

    inline String ask_keep_play() {
        return "^ Play the drawn card?";
    }

    inline String ask_target() {
        return "^ Specify the target to swap hand cards with";
    }

    inline String btn_ask(bool active) {
        return active ? "[Y]<ASK>" : "<ASK>";
    }

    inline String btn_auto() {
        return "<AUTO>";
    }

    inline String btn_keep(bool active) {
        return active ? "[R]<KEEP>" : "<KEEP>";
    }

    inline String btn_play(bool active) {
        return active ? "[G]<PLAY>" : "<PLAY>";
    }

    inline String btn_settings(bool active) {
        return active ? "[Y]<SETTINGS>" : "<SETTINGS>";
    }

    inline String info_0_rotate() {
        return "Hand cards transferred to next";
    }

    inline String info_7_swap(int i1, int i2) {
        snprintf(t, sizeof(t), "%s swapped hand cards with %s", p(i1), p(i2));
        return t;
    }

    inline String info_cannotDraw(int i1, int i2) {
        snprintf(t, sizeof(t), "%s cannot hold more than %d cards", p(i1), i2);
        return t;
    }

    inline String info_cannotPlay(String s) {
        snprintf(t, sizeof(t), "Cannot play %s", s);
        return t;
    }

    inline String info_challenge(int i1, int i2, int i3) {
        snprintf(t, sizeof(t), "%s doubted that %s still %s %s",
            p(i1), p(i2), (i2 == 0 ? "have" : "has"), c(i3));
        return t;
    }

    inline String info_challengeFailure(int i) {
        snprintf(t, sizeof(t), "Challenge failure, %s %s 6 cards",
            p(i), (i == 0 ? "draw" : "draws"));
        return t;
    }

    inline String info_challengeSuccess(int i) {
        snprintf(t, sizeof(t), "Challenge success, %s %s 4 cards",
            p(i), (i == 0 ? "draw" : "draws"));
        return t;
    }

    inline String info_clickAgainToPlay(String s) {
        snprintf(t, sizeof(t), "Click again to play %s", s);
        return t;
    }

    inline String info_dirChanged() {
        return "Direction changed";
    }

    inline String info_gameOver(int i1, int i2) {
        snprintf(t, sizeof(t), "Score: %d%s(%+d)[W]. Click UNO to restart",
            i1, (i2 < 0 ? "[R]" : "[G]"), i2);
        return t;
    }

    inline String info_ready() {
        return "GET READY";
    }

    inline String info_ruleSettings() {
        return "RULE SETTINGS";
    }

    inline String info_skipped(int i) {
        snprintf(t, sizeof(t), "%s: Skipped", p(i));
        return t;
    }

    inline String info_welcome() {
        return "WELCOME TO UNO! CLICK UNO TO START";
    }

    inline String info_yourTurn() {
        return "Select a card to play, or draw a card from deck";
    }

    inline String info_yourTurn_stack(int i1, int i2) {
        snprintf(t, sizeof(t), "Stack a %s card, or draw %d cards",
            (i2 == 1 ? "+2" : "+2/+4"), i1);
        return t;
    }

    inline String label_bgm() {
        return "BGM";
    }

    inline String label_forcePlay() {
        return "When you draw a playable card:";
    }

    inline String label_gameMode(int i) {
        return i == 0
            ? "Mode: Normal"
            : i == 1
            ? "Mode:   2vs2"
            : "Mode:    7-0";
    }

    inline String label_initialCards(int i) {
        snprintf(t, sizeof(t), "Initial cards: %02d", i);
        return t;
    }

    inline String label_leftArrow() {
        return "[Y]＜－";
    }

    inline String label_level(int i) {
        return i == 0 ? "Level:  EASY" : "Level:  HARD";
    }

    inline String label_no() {
        return "NO";
    }

    inline String label_remain_used(int i1, int i2) {
        snprintf(t, sizeof(t), "[Y]R%d[W]/[G]U%d", i1, i2);
        return t;
    }

    inline String label_rightArrow() {
        return "[Y]＋＞";
    }

    inline String label_score() {
        return "SCORE";
    }

    inline String label_snd() {
        return "SND";
    }

    inline String label_speed() {
        return "SPEED";
    }

    inline String label_stackRule(int i) {
        return i == 0
            ? "Stackable cards: NONE"
            : i == 1
            ? "Stackable cards:   +2"
            : "Stackable cards: +2+4";
    }

    inline String label_weak(int n, int e, int w, int s) {
        snprintf(t, sizeof(t), "WEAK:[%c]N[%c]E[%c]W[%c]S",
            (0 <= n && n < 5 ? "WRBGY"[n] : 'W'),
            (0 <= e && e < 5 ? "WRBGY"[e] : 'W'),
            (0 <= w && w < 5 ? "WRBGY"[w] : 'W'),
            (0 <= s && s < 5 ? "WRBGY"[s] : 'W'));
        return t;
    }

    inline String label_yes() {
        return "YES";
    }
};

class I18N_ja_JP : public I18N {
private:
    char t[128] = "";

    inline static String c(int i) {
        static String S[] = { "", "[R]赤色", "[B]青色", "[G]緑色", "[Y]黄色" };
        return 0 <= i && i < 5 ? S[i] : "????";
    }

    inline static String p(int i) {
        static String S[] = { "あなた", "西", "北", "東" };
        return 0 <= i && i < 4 ? S[i] : "????";
    }

public:
    inline String act_drawCard(int i, String s) {
        snprintf(t, sizeof(t), "%s: %s[W] を引く", p(i), s);
        return t;
    }

    inline String act_drawCardCount(int i1, int i2) {
        snprintf(t, sizeof(t), "%s: 手札を %d 枚引く", p(i1), i2);
        return t;
    }

    inline String act_pass(int i) {
        snprintf(t, sizeof(t), "%s: パス", p(i));
        return t;
    }

    inline String act_playCard(int i, String s) {
        snprintf(t, sizeof(t), "%s: %s", p(i), s);
        return t;
    }

    inline String act_playDraw2(int i1, int i2, int i3) {
        snprintf(t, sizeof(t), "%s: %sに手札を %d 枚引かせる", p(i1), p(i2), i3);
        return t;
    }

    inline String act_playRev(int i) {
        snprintf(t, sizeof(t), "%s: 方向を変える", p(i));
        return t;
    }

    inline String act_playSkip(int i1, int i2) {
        snprintf(t, sizeof(t), "%s: %sの番をスキップ", p(i1), p(i2));
        return t;
    }

    inline String act_playWild(int i1, int i2) {
        snprintf(t, sizeof(t), "%s: 次の色を%s[W]に変える", p(i1), c(i2));
        return t;
    }

    inline String act_playWildDraw4(int i1, int i2) {
        snprintf(t, sizeof(t), "%s: 色を変更 & %sに手札を 4 枚引かせる", p(i1), p(i2));
        return t;
    }

    inline String ask_challenge(int i1, int i2) {
        snprintf(t, sizeof(t), "^ %sの方は%sの手札[W]を持っていると思いますか?", p(i1), c(i2));
        return t;
    }

    inline String ask_color() {
        return "^ 次の色を指定してください";
    }

    inline String ask_keep_play() {
        return "^ 今すぐ引いたカードを出しますか?";
    }

    inline String ask_target() {
        return "^ 手札を交換する相手を指定してください";
    }

    inline String btn_ask(bool active) {
        return active ? "[Y]<任意>" : "<任意>";
    }

    inline String btn_auto() {
        return "<自動>";
    }

    inline String btn_keep(bool active) {
        return active ? "[R]<保留>" : "<保留>";
    }

    inline String btn_play(bool active) {
        return active ? "[G]<出す>" : "<出す>";
    }

    inline String btn_settings(bool active) {
        return active ? "[Y]<設定>" : "<設定>";
    }

    inline String info_0_rotate() {
        return "手札を次の方に転送しました";
    }

    inline String info_7_swap(int i1, int i2) {
        snprintf(t, sizeof(t), "%sは%sと手札を交換しました", p(i1), p(i2));
        return t;
    }

    inline String info_cannotDraw(int i1, int i2) {
        snprintf(t, sizeof(t), "%sは手札を %d 枚以上持てません", p(i1), i2);
        return t;
    }

    inline String info_cannotPlay(String s) {
        snprintf(t, sizeof(t), "%s[W] を出すことはできません", s);
        return t;
    }

    inline String info_challenge(int i1, int i2, int i3) {
        snprintf(t, sizeof(t), "%sは%sが%sの手札[W]を持っていると思う", p(i1), p(i2), c(i3));
        return t;
    }

    inline String info_challengeFailure(int i) {
        snprintf(t, sizeof(t), "チャレンジ失敗、%sは手札を 6 枚引く", p(i));
        return t;
    }

    inline String info_challengeSuccess(int i) {
        snprintf(t, sizeof(t), "チャレンジ成功、%sは手札を 4 枚引く", p(i));
        return t;
    }

    inline String info_clickAgainToPlay(String s) {
        snprintf(t, sizeof(t), "もう一度クリックして %s[W] を出す", s);
        return t;
    }

    inline String info_dirChanged() {
        return "方向が変わりました";
    }

    inline String info_gameOver(int i1, int i2) {
        snprintf(t, sizeof(t), "スコア：%d%s(%+d)[W]. UNO をクリックして再開",
            i1, (i2 < 0 ? "[R]" : "[G]"), i2);
        return t;
    }

    inline String info_ready() {
        return "準備完了";
    }

    inline String info_ruleSettings() {
        return "ルール設定";
    }

    inline String info_skipped(int i) {
        snprintf(t, sizeof(t), "%sの番はスキップされました", p(i));
        return t;
    }

    inline String info_welcome() {
        return "ウノへようこそ! UNO をクリックしてゲームスタート";
    }

    inline String info_yourTurn() {
        return "手札を一枚出すか、デッキから手札を一枚引いてください";
    }

    inline String info_yourTurn_stack(int i1, int i2) {
        snprintf(t, sizeof(t), "%s を一枚重ねるか、デッキから手札を %d 枚引いてください",
            (i2 == 1 ? "+2" : "+2/+4"), i1);
        return t;
    }

    inline String label_bgm() {
        return "音楽";
    }

    inline String label_forcePlay() {
        return "出せる手札を引いた時:";
    }

    inline String label_gameMode(int i) {
        return i == 0
            ? "遊び方: 一般"
            : i == 1
            ? "遊び方: 2vs2"
            : "遊び方:  7-0";
    }

    inline String label_initialCards(int i) {
        snprintf(t, sizeof(t), "最初の手札数: %02d", i);
        return t;
    }

    inline String label_leftArrow() {
        return "[Y]＜－";
    }

    inline String label_level(int i) {
        return i == 0 ? "難易度: 簡単" : "難易度: 困難";
    }

    inline String label_no() {
        return "いいえ";
    }

    inline String label_remain_used(int i1, int i2) {
        snprintf(t, sizeof(t), "[Y]残%d[G]使%d", i1, i2);
        return t;
    }

    inline String label_rightArrow() {
        return "[Y]＋＞";
    }

    inline String label_score() {
        return "スコア";
    }

    inline String label_snd() {
        return "音声";
    }

    inline String label_speed() {
        return "速さ";
    }

    inline String label_stackRule(int i) {
        return i == 0
            ? "積み重ね: 　　不可"
            : i == 1
            ? "積み重ね: ＋２のみ"
            : "積み重ね: ＋２＋４";
    }

    inline String label_weak(int n, int e, int w, int s) {
        snprintf(t, sizeof(t), "弱色:[%c]N[%c]E[%c]W[%c]S",
            (0 <= n && n < 5 ? "WRBGY"[n] : 'W'),
            (0 <= e && e < 5 ? "WRBGY"[e] : 'W'),
            (0 <= w && w < 5 ? "WRBGY"[w] : 'W'),
            (0 <= s && s < 5 ? "WRBGY"[s] : 'W'));
        return t;
    }

    inline String label_yes() {
        return "はい";
    }
};

class I18N_zh_CN : public I18N {
private:
    char t[128] = "";

    inline static String c(int i) {
        static String S[] = { "", "[R]红色", "[B]蓝色", "[G]绿色", "[Y]黄色" };
        return 0 <= i && i < 5 ? S[i] : "????";
    }

    inline static String p(int i) {
        static String S[] = { "你", "西家", "北家", "东家" };
        return 0 <= i && i < 4 ? S[i] : "????";
    }

public:
    inline String act_drawCard(int i, String s) {
        snprintf(t, sizeof(t), "%s: 摸到 %s", p(i), s);
        return t;
    }

    inline String act_drawCardCount(int i1, int i2) {
        snprintf(t, sizeof(t), "%s: 摸 %d 张牌", p(i1), i2);
        return t;
    }

    inline String act_pass(int i) {
        snprintf(t, sizeof(t), "%s: 过牌", p(i));
        return t;
    }

    inline String act_playCard(int i, String s) {
        snprintf(t, sizeof(t), "%s: %s", p(i), s);
        return t;
    }

    inline String act_playDraw2(int i1, int i2, int i3) {
        snprintf(t, sizeof(t), "%s: 令%s摸 %d 张牌", p(i1), p(i2), i3);
        return t;
    }

    inline String act_playRev(int i) {
        snprintf(t, sizeof(t), "%s: 改变方向", p(i));
        return t;
    }

    inline String act_playSkip(int i1, int i2) {
        snprintf(t, sizeof(t), "%s: 跳过%s的回合", p(i1), p(i2));
        return t;
    }

    inline String act_playWild(int i1, int i2) {
        snprintf(t, sizeof(t), "%s: 将接下来的合法颜色改为%s", p(i1), c(i2));
        return t;
    }

    inline String act_playWildDraw4(int i1, int i2) {
        snprintf(t, sizeof(t), "%s: 变色 & 令%s摸 4 张牌", p(i1), p(i2));
        return t;
    }

    inline String ask_challenge(int i1, int i2) {
        snprintf(t, sizeof(t), "^ 你是否认为%s仍有%s牌?", p(i1), c(i2));
        return t;
    }

    inline String ask_color() {
        return "^ 指定接下来的合法颜色";
    }

    inline String ask_keep_play() {
        return "^ 是否打出摸到的牌?";
    }

    inline String ask_target() {
        return "^ 指定换牌目标";
    }

    inline String btn_ask(bool active) {
        return active ? "[Y]<询问>" : "<询问>";
    }

    inline String btn_auto() {
        return "<托管>";
    }

    inline String btn_keep(bool active) {
        return active ? "[R]<保留>" : "<保留>";
    }

    inline String btn_play(bool active) {
        return active ? "[G]<打出>" : "<打出>";
    }

    inline String btn_settings(bool active) {
        return active ? "[Y]<设置>" : "<设置>";
    }

    inline String info_0_rotate() {
        return "所有人将牌传给下家";
    }

    inline String info_7_swap(int i1, int i2) {
        snprintf(t, sizeof(t), "%s和%s换牌", p(i1), p(i2));
        return t;
    }

    inline String info_cannotDraw(int i1, int i2) {
        snprintf(t, sizeof(t), "%s最多保留 %d 张牌", p(i1), i2);
        return t;
    }

    inline String info_cannotPlay(String s) {
        snprintf(t, sizeof(t), "无法打出 %s", s);
        return t;
    }

    inline String info_challenge(int i1, int i2, int i3) {
        snprintf(t, sizeof(t), "%s认为%s仍有%s牌", p(i1), p(i2), c(i3));
        return t;
    }

    inline String info_challengeFailure(int i) {
        snprintf(t, sizeof(t), "挑战失败, %s摸 6 张牌", p(i));
        return t;
    }

    inline String info_challengeSuccess(int i) {
        snprintf(t, sizeof(t), "挑战成功, %s摸 4 张牌", p(i));
        return t;
    }

    inline String info_clickAgainToPlay(String s) {
        snprintf(t, sizeof(t), "再次点击以打出 %s", s);
        return t;
    }

    inline String info_dirChanged() {
        return "方向已改变";
    }

    inline String info_gameOver(int i1, int i2) {
        snprintf(t, sizeof(t), "你的分数为 %d%s(%+d)[W], 点击 UNO 重新开始游戏",
            i1, (i2 < 0 ? "[G]" : "[R]"), i2);
        return t;
    }

    inline String info_ready() {
        return "准备";
    }

    inline String info_ruleSettings() {
        return "规则设置";
    }

    inline String info_skipped(int i) {
        snprintf(t, sizeof(t), "%s: 被跳过", p(i));
        return t;
    }

    inline String info_welcome() {
        return "欢迎来到优诺! 点击 UNO 开始游戏";
    }

    inline String info_yourTurn() {
        return "选择一张牌打出, 或从发牌堆摸一张牌";
    }

    inline String info_yourTurn_stack(int i1, int i2) {
        snprintf(t, sizeof(t), "叠加一张 %s, 或从发牌堆摸 %d 张牌",
            (i2 == 1 ? "+2" : "+2/+4"), i1);
        return t;
    }

    inline String label_bgm() {
        return "音乐";
    }

    inline String label_forcePlay() {
        return "摸到可出的牌时, 是否打出:";
    }

    inline String label_gameMode(int i) {
        return i == 0
            ? "玩法: 通常"
            : i == 1
            ? "玩法: 2vs2"
            : "玩法:  7-0";
    }

    inline String label_initialCards(int i) {
        snprintf(t, sizeof(t), "发牌张数: %02d", i);
        return t;
    }

    inline String label_leftArrow() {
        return "[Y]＜－";
    }

    inline String label_level(int i) {
        return i == 0 ? "难度: 简单" : "难度: 困难";
    }

    inline String label_no() {
        return "否";
    }

    inline String label_remain_used(int i1, int i2) {
        snprintf(t, sizeof(t), "[Y]剩%d[G]用%d", i1, i2);
        return t;
    }

    inline String label_rightArrow() {
        return "[Y]＋＞";
    }

    inline String label_score() {
        return "分数";
    }

    inline String label_snd() {
        return "音效";
    }

    inline String label_speed() {
        return "速度";
    }

    inline String label_stackRule(int i) {
        return i == 0
            ? "允许叠牌: 　不允许"
            : i == 1
            ? "允许叠牌: 只有＋２"
            : "允许叠牌: ＋２＋４";
    }

    inline String label_weak(int n, int e, int w, int s) {
        snprintf(t, sizeof(t), "弱色:[%c]N[%c]E[%c]W[%c]S",
            (0 <= n && n < 5 ? "WRBGY"[n] : 'W'),
            (0 <= e && e < 5 ? "WRBGY"[e] : 'W'),
            (0 <= w && w < 5 ? "WRBGY"[w] : 'W'),
            (0 <= s && s < 5 ? "WRBGY"[s] : 'W'));
        return t;
    }

    inline String label_yes() {
        return "是";
    }
};

#endif // __I18N_HPP_494649FDFA62B3C015120BCB9BE17613__

// E.O.F
