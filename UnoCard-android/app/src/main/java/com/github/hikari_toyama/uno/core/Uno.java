//==============================================================================
//
// Uno Card Game 4 Droid
// Author: Hikari Toyama
// Compile Environment: Android Studio Rabbit 3
// COPYRIGHT HIKARI TOYAMA, 1992-2027. ALL RIGHTS RESERVED.
//
//==============================================================================

package com.github.hikari_toyama.uno.core;

import static com.github.hikari_toyama.uno.core.Color.NONE;
import static com.github.hikari_toyama.uno.core.Content.DRAW2;
import static com.github.hikari_toyama.uno.core.Content.WILD;
import static com.github.hikari_toyama.uno.core.Content.WILD_DRAW4;

import android.content.Context;
import android.util.Log;

import com.github.hikari_toyama.uno.R;

import org.opencv.android.Utils;
import org.opencv.core.Mat;
import org.opencv.imgproc.Imgproc;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Uno Runtime Class (Singleton).
 */
public class Uno {
    /**
     * Easy level ID.
     */
    public static final int LEVEL_EASY = 0;

    /**
     * Hard level ID.
     */
    public static final int LEVEL_HARD = 1;

    /**
     * Normal mode.
     */
    public static final int MODE_NORMAL = 0;

    /**
     * 2vs2 mode.
     */
    public static final int MODE_2VS2 = 1;

    /**
     * 7-0 mode.
     */
    public static final int MODE_7_0 = 2;

    /**
     * Direction value (clockwise).
     */
    public static final int DIR_LEFT = 1;

    /**
     * Direction value (counterclockwise).
     */
    public static final int DIR_RIGHT = 3;

    /**
     * In this application, everyone can hold 26 cards at most.
     */
    public static final int MAX_HOLD_CARDS = 26;

    /**
     * Log tag.
     */
    static final String TAG = "Uno";

    /**
     * Our singleton instance.
     */
    static Uno instance = null;

    /**
     * Game players.
     */
    Player[] p;

    /**
     * Card back image resource.
     */
    Mat backImage;

    /**
     * Background image resource (for welcome screen).
     */
    Mat bgWelcome;

    /**
     * Background image resource (Direction: COUNTERCLOCKWISE).
     */
    Mat bgCounter;

    /**
     * Background image resource (Direction: CLOCKWISE).
     */
    Mat bgClockwise;

    /**
     * Image resources for wild cards.
     */
    Mat[] wImage;

    /**
     * Image resources for wild +4 cards.
     */
    Mat[] w4Image;

    /**
     * Player in turn. Must be one of the following:
     * Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     */
    int now;

    /**
     * Current level (LEVEL_EASY / LEVEL_HARD).
     */
    int level;

    /**
     * Game mode (MODE_NORMAL / MODE_2VS2 / MODE_7_0).
     */
    int gameMode;

    /**
     * Current action sequence (DIR_LEFT / DIR_RIGHT).
     */
    int direction;

    /**
     * 0: No cards can be stacked.
     * 1: Only +2 cards can be stacked.
     * 2: +2 & +4 cards can be stacked.
     */
    int stackRule;

    /**
     * Only available in stack rule. When a +2/+4 card is put down, the next
     * player may transfer the punishment to their next player by stacking
     * another +2/+4 card. Finally, the first one who does not stack a +2/+4
     * card must draw all the required cards. This counter records that how
     * many required cards need to be drawn by the final player. When this
     * value is not zero, only +2/+4 cards are legal to play.
     */
    int stackCount;

    /**
     * How many initial cards for everyone in each game.
     * This value can be set to 5~20. Default to 7.
     */
    int initialCards;

    /**
     * 0: When you draw a playable card, you must keep it in hand.
     * 1: When you draw a playable card, choose to play it or not.
     * 2: When you draw a playable card, you must play it.
     */
    int forcePlayRule;

    /**
     * This binary value shows that which cards are legal to play. When
     * 0x01LL == ((legality >> i) & 0x01LL), the card with id number i
     * is legal to play. When the recent-played-card queue changes,
     * this value will be updated automatically.
     */
    long legality;

    /**
     * Card map. table[i] stores the card instance of id number i.
     */
    Card[] table;

    /**
     * Card deck (ready to use).
     */
    List<Card> deck;

    /**
     * Used cards.
     */
    List<Card> used;

    /**
     * Recent played cards.
     */
    RecentInfo[] recent, constRecent;

    /**
     * Random generator.
     */
    final Random gen = new Random();

    /**
     * Access colorAnalysis[A] to get how many cards in color A are used.
     * Access contentAnalysis[B] to get how many cards in content B are used.
     */
    int[] colorAnalysis, contentAnalysis;

    /**
     * Singleton, hide default constructor.
     *
     * @param c Pass a context object to let us get the card image
     *          resources stored in this application.
     * @throws IOException Thrown if failed to load image resources.
     */
    Uno(Context c) throws IOException {
        Mat[] br, dk;
        int i, done, total;

        // Preparations
        done = 0;
        total = 120;
        Log.i(TAG, "Loading... (0%%)");

        // Load card back and background image resources
        backImage = Utils.loadResource(c, R.raw.back);
        bgWelcome = Utils.loadResource(c, R.raw.bg_welcome);
        bgCounter = Utils.loadResource(c, R.raw.bg_counter);
        bgClockwise = Utils.loadResource(c, R.raw.bg_clockwise);
        Imgproc.cvtColor(backImage, backImage, Imgproc.COLOR_BGRA2RGBA);
        Imgproc.cvtColor(bgWelcome, bgWelcome, Imgproc.COLOR_BGRA2RGBA);
        Imgproc.cvtColor(bgCounter, bgCounter, Imgproc.COLOR_BGRA2RGBA);
        Imgproc.cvtColor(bgClockwise, bgClockwise, Imgproc.COLOR_BGRA2RGBA);
        Log.i(TAG, "Loading... (" + (100 * (done += 4) / total) + "%)");

        // Load cards' front image resources
        br = new Mat[]{
                Utils.loadResource(c, R.raw.front_r0),
                Utils.loadResource(c, R.raw.front_r1),
                Utils.loadResource(c, R.raw.front_r2),
                Utils.loadResource(c, R.raw.front_r3),
                Utils.loadResource(c, R.raw.front_r4),
                Utils.loadResource(c, R.raw.front_r5),
                Utils.loadResource(c, R.raw.front_r6),
                Utils.loadResource(c, R.raw.front_r7),
                Utils.loadResource(c, R.raw.front_r8),
                Utils.loadResource(c, R.raw.front_r9),
                Utils.loadResource(c, R.raw.front_rd),
                Utils.loadResource(c, R.raw.front_rr),
                Utils.loadResource(c, R.raw.front_rs),
                Utils.loadResource(c, R.raw.front_b0),
                Utils.loadResource(c, R.raw.front_b1),
                Utils.loadResource(c, R.raw.front_b2),
                Utils.loadResource(c, R.raw.front_b3),
                Utils.loadResource(c, R.raw.front_b4),
                Utils.loadResource(c, R.raw.front_b5),
                Utils.loadResource(c, R.raw.front_b6),
                Utils.loadResource(c, R.raw.front_b7),
                Utils.loadResource(c, R.raw.front_b8),
                Utils.loadResource(c, R.raw.front_b9),
                Utils.loadResource(c, R.raw.front_bd),
                Utils.loadResource(c, R.raw.front_br),
                Utils.loadResource(c, R.raw.front_bs),
                Utils.loadResource(c, R.raw.front_g0),
                Utils.loadResource(c, R.raw.front_g1),
                Utils.loadResource(c, R.raw.front_g2),
                Utils.loadResource(c, R.raw.front_g3),
                Utils.loadResource(c, R.raw.front_g4),
                Utils.loadResource(c, R.raw.front_g5),
                Utils.loadResource(c, R.raw.front_g6),
                Utils.loadResource(c, R.raw.front_g7),
                Utils.loadResource(c, R.raw.front_g8),
                Utils.loadResource(c, R.raw.front_g9),
                Utils.loadResource(c, R.raw.front_gd),
                Utils.loadResource(c, R.raw.front_gr),
                Utils.loadResource(c, R.raw.front_gs),
                Utils.loadResource(c, R.raw.front_y0),
                Utils.loadResource(c, R.raw.front_y1),
                Utils.loadResource(c, R.raw.front_y2),
                Utils.loadResource(c, R.raw.front_y3),
                Utils.loadResource(c, R.raw.front_y4),
                Utils.loadResource(c, R.raw.front_y5),
                Utils.loadResource(c, R.raw.front_y6),
                Utils.loadResource(c, R.raw.front_y7),
                Utils.loadResource(c, R.raw.front_y8),
                Utils.loadResource(c, R.raw.front_y9),
                Utils.loadResource(c, R.raw.front_yd),
                Utils.loadResource(c, R.raw.front_yr),
                Utils.loadResource(c, R.raw.front_ys),
                Utils.loadResource(c, R.raw.front_kw),
                Utils.loadResource(c, R.raw.front_kw4)
        };
        dk = new Mat[]{
                Utils.loadResource(c, R.raw.dark_r0),
                Utils.loadResource(c, R.raw.dark_r1),
                Utils.loadResource(c, R.raw.dark_r2),
                Utils.loadResource(c, R.raw.dark_r3),
                Utils.loadResource(c, R.raw.dark_r4),
                Utils.loadResource(c, R.raw.dark_r5),
                Utils.loadResource(c, R.raw.dark_r6),
                Utils.loadResource(c, R.raw.dark_r7),
                Utils.loadResource(c, R.raw.dark_r8),
                Utils.loadResource(c, R.raw.dark_r9),
                Utils.loadResource(c, R.raw.dark_rd),
                Utils.loadResource(c, R.raw.dark_rr),
                Utils.loadResource(c, R.raw.dark_rs),
                Utils.loadResource(c, R.raw.dark_b0),
                Utils.loadResource(c, R.raw.dark_b1),
                Utils.loadResource(c, R.raw.dark_b2),
                Utils.loadResource(c, R.raw.dark_b3),
                Utils.loadResource(c, R.raw.dark_b4),
                Utils.loadResource(c, R.raw.dark_b5),
                Utils.loadResource(c, R.raw.dark_b6),
                Utils.loadResource(c, R.raw.dark_b7),
                Utils.loadResource(c, R.raw.dark_b8),
                Utils.loadResource(c, R.raw.dark_b9),
                Utils.loadResource(c, R.raw.dark_bd),
                Utils.loadResource(c, R.raw.dark_br),
                Utils.loadResource(c, R.raw.dark_bs),
                Utils.loadResource(c, R.raw.dark_g0),
                Utils.loadResource(c, R.raw.dark_g1),
                Utils.loadResource(c, R.raw.dark_g2),
                Utils.loadResource(c, R.raw.dark_g3),
                Utils.loadResource(c, R.raw.dark_g4),
                Utils.loadResource(c, R.raw.dark_g5),
                Utils.loadResource(c, R.raw.dark_g6),
                Utils.loadResource(c, R.raw.dark_g7),
                Utils.loadResource(c, R.raw.dark_g8),
                Utils.loadResource(c, R.raw.dark_g9),
                Utils.loadResource(c, R.raw.dark_gd),
                Utils.loadResource(c, R.raw.dark_gr),
                Utils.loadResource(c, R.raw.dark_gs),
                Utils.loadResource(c, R.raw.dark_y0),
                Utils.loadResource(c, R.raw.dark_y1),
                Utils.loadResource(c, R.raw.dark_y2),
                Utils.loadResource(c, R.raw.dark_y3),
                Utils.loadResource(c, R.raw.dark_y4),
                Utils.loadResource(c, R.raw.dark_y5),
                Utils.loadResource(c, R.raw.dark_y6),
                Utils.loadResource(c, R.raw.dark_y7),
                Utils.loadResource(c, R.raw.dark_y8),
                Utils.loadResource(c, R.raw.dark_y9),
                Utils.loadResource(c, R.raw.dark_yd),
                Utils.loadResource(c, R.raw.dark_yr),
                Utils.loadResource(c, R.raw.dark_ys),
                Utils.loadResource(c, R.raw.dark_kw),
                Utils.loadResource(c, R.raw.dark_kw4)
        };
        for (i = 0; i < 54; ++i) {
            Imgproc.cvtColor(br[i], br[i], Imgproc.COLOR_BGRA2RGBA);
            Imgproc.cvtColor(dk[i], dk[i], Imgproc.COLOR_BGRA2RGBA);
            Log.i(TAG, "Loading... (" + (100 * (done += 2) / total) + "%)");
        }

        // Load colored wild & wild +4 image resources
        wImage = new Mat[]{
                br[52],
                Utils.loadResource(c, R.raw.front_rw),
                Utils.loadResource(c, R.raw.front_bw),
                Utils.loadResource(c, R.raw.front_gw),
                Utils.loadResource(c, R.raw.front_yw)
        };
        w4Image = new Mat[]{
                br[53],
                Utils.loadResource(c, R.raw.front_rw4),
                Utils.loadResource(c, R.raw.front_bw4),
                Utils.loadResource(c, R.raw.front_gw4),
                Utils.loadResource(c, R.raw.front_yw4)
        };
        for (i = 1; i < 5; ++i) {
            Imgproc.cvtColor(wImage[i], wImage[i], Imgproc.COLOR_BGRA2RGBA);
            Imgproc.cvtColor(w4Image[i], w4Image[i], Imgproc.COLOR_BGRA2RGBA);
            Log.i(TAG, "Loading... (" + (100 * (done += 2) / total) + "%)");
        }

        // Generate 54 types of cards
        table = new Card[54];
        for (i = 0; i < 54; ++i) {
            table[i] = new Card(
                    /* image   */ br[i],
                    /* darkImg */ dk[i],
                    /* color   */ Color.values()[i < 52 ? i / 13 + 1 : 0],
                    /* content */ Content.values()[i < 52 ? i % 13 : i - 39]
            );
        }

        // Initialize other members
        initialCards = 7;
        now = Player.YOU;
        level = LEVEL_EASY;
        gameMode = MODE_NORMAL;
        deck = new ArrayList<>();
        used = new ArrayList<>();
        colorAnalysis = new int[Color.values().length];
        contentAnalysis = new int[Content.values().length];
        legality = stackCount = stackRule = forcePlayRule = direction = 0;
        p = new Player[4];
        recent = new RecentInfo[4];
        constRecent = new RecentInfo[4];
        for (i = 0; i < 4; ++i) {
            p[i] = new Player();
            recent[i] = new RecentInfo();
            constRecent[i] = new RecentInfo();
        }
    }

    /**
     * Fake C++ Macro
     * <code>
     * #define MASK_BEGIN_TO_I(i) (~(0xffffffffU << (i)))
     * </code>
     */
    static int MASK_BEGIN_TO_I(int i) {
        return ~(0xffffffff << i);
    }

    /**
     * Fake C++ Macro
     * <code>
     * #define MASK_I_TO_END(i) (0xffffffffU << (i))
     * </code>
     */
    static int MASK_I_TO_END(int i) {
        return 0xffffffff << i;
    }

    /**
     * Fake C++ Macro
     * <code>
     * #define MAKE_PUBLIC(u, p) do {                   \
     * Player* pl = (u)->getPlayer(p);                  \
     * std::sort(pl->hand.begin(), pl->hand.end());     \
     * pl->open = MASK_BEGIN_TO_I(pl->getHandSize());   \
     * } while (false)
     * </code>
     */
    static void MAKE_PUBLIC(Uno u, int p) {
        Player pl = u.getPlayer(p);
        pl.hand.sort(null);
        pl.open = MASK_BEGIN_TO_I(pl.getHandSize());
    }

    /**
     * @param c Pass a context object to let us get the card image
     *          resources stored in this application.
     * @return Reference of our singleton.
     */
    public static synchronized Uno getInstance(Context c) {
        if (instance == null) {
            try {
                instance = new Uno(c);
            } catch (IOException e) {
                // Won't happen, since resources are bounded in our application.
                throw new AssertionError(e);
            }
        }

        return instance;
    }

    /**
     * @param who Get which player's instance. Must be one of the following:
     *            Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     * @return Specified player's instance.
     */
    public Player getPlayer(int who) {
        return p[who & 0x03];
    }

    /**
     * @param whom Get whose hand cards.
     * @return Same as this->getPlayer(whom)->getHand().
     */
    public List<Card> getHandOf(int whom) {
        return p[whom & 0x03].getHand();
    }

    /**
     * @return Card back image resource.
     */
    public Mat getBackImage() {
        return backImage;
    }

    /**
     * @return Background image resource in current direction.
     */
    public Mat getBackground() {
        return direction == DIR_LEFT
                ? bgClockwise
                : direction == DIR_RIGHT
                ? bgCounter
                : bgWelcome;
    }

    /**
     * When a player played a Wild card and specified a following legal color,
     * get the corresponding color-filled image here, and show it in recent
     * card area.
     *
     * @param color The Wild image with which color filled you want to get.
     * @return Corresponding color-filled image.
     */
    public Mat getColoredWildImage(Color color) {
        return wImage[color.ordinal()];
    }

    /**
     * When a player played a Wild +4 card and specified a following legal
     * color, get the corresponding color-filled image here, and show it in
     * recent card area.
     *
     * @param color The Wild +4 image with which color filled you want to get.
     * @return Corresponding color-filled image.
     */
    public Mat getColoredWildDraw4Image(Color color) {
        return w4Image[color.ordinal()];
    }

    /**
     * @return Player in turn. Must be one of the following:
     * Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     */
    public int getNow() {
        return now;
    }

    /**
     * @return &this->p[this->getNow()].
     */
    public Player getCurrPlayer() {
        return p[getNow()];
    }

    /**
     * Switch to next player's turn.
     *
     * @return Player in turn after switched. Must be one of the following:
     * Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     */
    public int switchNow() {
        return (now = (now + direction) % 4);
    }

    /**
     * @return Current player's next player. Must be one of the following:
     * Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     */
    public int getNext() {
        return (now + direction) % 4;
    }

    /**
     * @return &this->p[this->getNext()].
     */
    public Player getNextPlayer() {
        return p[getNext()];
    }

    /**
     * @return Current player's opposite player. Must be one of the following:
     * Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     */
    public int getOppo() {
        return now ^ 0x02;
    }

    /**
     * @return &this->p[this->getOppo()].
     */
    public Player getOppoPlayer() {
        return p[getOppo()];
    }

    /**
     * @return Current player's previous player. Must be one of the following:
     * Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     */
    public int getPrev() {
        return (4 + now - direction) % 4;
    }

    /**
     * @return &this->p[this->getPrev()].
     */
    public Player getPrevPlayer() {
        return p[getPrev()];
    }

    /**
     * @return Current level (LEVEL_EASY / LEVEL_HARD).
     */
    public int getLevel() {
        return level;
    }

    /**
     * @param level Must be LEVEL_EASY or LEVEL_HARD.
     */
    public void setLevel(int level) {
        if (level == LEVEL_EASY || level == LEVEL_HARD) {
            this.level = level;
        }
    }

    /**
     * @return Current game mode (MODE_NORMAL / MODE_2VS2 / MODE_7_0).
     */
    public int getGameMode() {
        return gameMode;
    }

    /**
     * @param mode Must be MODE_NORMAL, MODE_2VS2 or MODE_7_0.
     */
    public void setGameMode(int mode) {
        if (mode == MODE_NORMAL || mode == MODE_2VS2 || mode == MODE_7_0) {
            gameMode = mode;
        }
    }

    /**
     * Switch current action sequence. The value of [direction] will be
     * switched between DIR_LEFT and DIR_RIGHT.
     */
    public void switchDirection() {
        direction = 4 - direction;
    }

    /**
     * Can or cannot stack +2/+4 cards. If stackable, when you put down a +2/+4
     * card, the next player may transfer the punishment to their next player
     * by stacking another +2/+4 card. Finally, the first one who does not
     * stack a +2/+4 card must draw all required cards.
     *
     * @return 0: No cards can be stacked.
     * 1: Only +2 cards can be stacked.
     * 2: +2 & +4 cards can be stacked.
     */
    public int getStackRule() {
        return stackRule;
    }

    /**
     * @param rule 0: No cards can be stacked.
     *             1: Only +2 cards can be stacked.
     *             2: +2 & +4 cards can be stacked.
     */
    public void setStackRule(int rule) {
        if (0 <= rule && rule <= 2) {
            stackRule = rule;
        }
    }

    /**
     * Only available in +2 stack rule. In this rule, when a +2 card is put
     * down, the next player may transfer the punishment to their next player
     * by stacking another +2 card. Finally, the first one who does not stack
     * a +2 card must draw all required cards.
     *
     * @return This counter records that how many required cards need to be
     * drawn by the final player. When this value is not zero, only +2 cards
     * are legal to play.
     */
    public int getStackCount() {
        return stackCount;
    }

    /**
     * @return How many initial cards for everyone in each game.
     */
    public int getInitialCards() {
        return initialCards;
    }

    /**
     * @param initialCards Support 5~20.
     */
    public void setInitialCards(int initialCards) {
        if (5 <= initialCards && initialCards <= 20) {
            this.initialCards = initialCards;
        }
    }

    /**
     * Add an initial card for everyone.
     * Initial cards can be increased to 20 at most.
     */
    public void increaseInitialCards() {
        if (++initialCards > 20) {
            initialCards = 20;
        }
    }

    /**
     * Remove an initial card for everyone.
     * Initial cards can be decreased to 5 at least.
     */
    public void decreaseInitialCards() {
        if (--initialCards < 5) {
            initialCards = 5;
        }
    }

    /**
     * @return This value tells that what's the next step
     * after you drew a playable card in your action.
     * 0: When you draw a playable card, you must keep it in hand.
     * 1: When you draw a playable card, choose to play it or not.
     * 2: When you draw a playable card, you must play it.
     */
    public int getForcePlayRule() {
        return forcePlayRule;
    }

    /**
     * @param rule 0: When you draw a playable card, you must keep it in hand.
     *             1: When you draw a playable card, choose to play it or not.
     *             2: When you draw a playable card, you must play it.
     */
    public void setForcePlayRule(int rule) {
        if (0 <= rule && rule <= 2) {
            forcePlayRule = rule;
        }
    }

    /**
     * Find a card instance in card table.
     *
     * @param color   Color of the card you want to get.
     * @param content Content of the card you want to get.
     * @return Corresponding card instance.
     */
    public Card findCard(Color color, Content content) {
        return color != NONE && content.ordinal() < WILD.ordinal()
                ? table[13 * (color.ordinal() - 1) + content.ordinal()]
                : color == NONE && content.ordinal() >= WILD.ordinal()
                ? table[39 + content.ordinal()]
                : null;
    }

    /**
     * @return How many cards in deck (haven't been used yet).
     */
    public int getDeckCount() {
        return deck.size();
    }

    /**
     * @return How many cards have been used.
     */
    public int getUsedCount() {
        return used.size()
                + (recent[0].card != null ? 1 : 0)
                + (recent[1].card != null ? 1 : 0)
                + (recent[2].card != null ? 1 : 0)
                + (recent[3].card != null ? 1 : 0);
    }

    /**
     * @return Info of recent played cards. An array of RecentInfo objects
     * will be returned. Access getRecentInfo()[3] for the info of the last
     * played card, and getRecentInfo()[2] for the info of the next-to-last
     * played card, etc.
     */
    public RecentInfo[] getRecentInfo() {
        for (int i = 0; i < recent.length; ++i) {
            constRecent[i].card = recent[i].card;
            constRecent[i].color = recent[i].color;
        }

        return constRecent;
    }

    /**
     * @return Color of the last played card.
     */
    public Color lastColor() {
        return recent[3].color;
    }

    /**
     * @return Color of the next-to-last played card.
     */
    public Color next2lastColor() {
        return recent[2].color;
    }

    /**
     * Access colorAnalysis[A] to get how many cards in color A are used.
     *
     * @param A Provide the parameter A.
     * @return Value of colorAnalysis[A].
     */
    public int getColorAnalysis(Color A) {
        return colorAnalysis[A.ordinal()];
    }

    /**
     * Access contentAnalysis[B] to get how many cards in content B are used.
     *
     * @param B Provide the parameter B.
     * @return Value of contentAnalysis[B].
     */
    public int getContentAnalysis(Content B) {
        return contentAnalysis[B.ordinal()];
    }

    /**
     * Start a new Uno game. Shuffle cards, let everyone draw 7 cards,
     * then determine our start card.
     */
    public void start() {
        int i, j;
        long seed;
        Card card;

        // Reset direction
        direction = DIR_LEFT;

        // In +2 stack rule, reset the stack counter
        stackCount = 0;

        // Clear analysis data
        Arrays.fill(colorAnalysis, 0);
        Arrays.fill(contentAnalysis, 0);

        // Clear card deck, used card deck, recent played cards,
        // everyone's hand cards, and everyone's strong/weak colors
        deck.clear();
        used.clear();
        for (i = 0; i < 4; ++i) {
            recent[i].card = null;
            recent[i].color = NONE;
            p[i].open = 0x00;
            p[i].hand.clear();
            p[i].weakColor = NONE;
            p[i].strongColor = NONE;
        }

        // Generate a temporary sequenced card deck
        for (i = 0; i < 54; ++i) {
            card = table[i];
            switch (card.content) {
                case WILD:
                case WILD_DRAW4:
                    deck.add(card);
                    deck.add(card);
                    deck.add(card);
                    deck.add(card);
                    break;

                case NUM0:
                    deck.add(card);
                    break;

                default:
                    deck.add(card);
                    deck.add(card);
                    break;
            }
        }

        // Shuffle cards
        gen.setSeed(seed = System.currentTimeMillis());
        Collections.shuffle(deck, gen);

        // Determine a start card as the previous played card
        do {
            card = deck.remove(deck.size() - 1);
            if (card.isWild()) {
                // Start card cannot be a wild card, so return it
                // to the bottom of card deck and pick another card
                deck.add(0, card);
            } else {
                // Any non-wild card can be start card, start card determined
                recent[3].card = card;
                recent[3].color = card.color;
                ++contentAnalysis[card.content.ordinal()];
                ++colorAnalysis[card.color.ordinal()];
            }
        } while (recent[3].card == null);

        // Let everyone draw initial cards
        for (i = 0; i < initialCards; ++i) {
            for (j = 0; j < 4; ++j) {
                draw(j, /* force */ true);
            }
        }

        // Specify dealer
        now = gen.nextInt(4);
        Log.i(TAG, "Game " + seed + " starts with " + card.name);
    }

    /**
     * Call this function when someone needs to draw a card.
     * <p>
     * NOTE: Everyone can hold 26 cards at most in this program, so even if this
     * function is called, the specified player may not draw a card as a result.
     *
     * @param who   Who draws a card. Must be one of the following values:
     *              Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     * @param force Pass true if the specified player is required to draw cards,
     *              i.e. previous player played a [+2] or [wild +4] to let this
     *              player draw cards. Or false if the specified player draws a
     *              card by themselves in their action.
     * @return Index of the drawn card in hand, or -1 if the specified player
     * didn't draw a card because of the limitation.
     */
    public int draw(int who, boolean force) {
        Card card;
        int i = -1;

        if (0 <= who && who < 4) {
            var h = p[who].hand;

            if (stackCount > 0) {
                --stackCount;
            } else if (!force) {
                // Draw a card by player themselves, register weak color
                // Notice that weak color cannot also be strong color
                p[who].weakColor = lastColor();
                if (p[who].strongColor == lastColor()) {
                    p[who].strongColor = NONE;
                }
            }

            if (h.size() >= MAX_HOLD_CARDS) {
                // In +2 stack rule, if someone cannot draw all required cards
                // because of the max-hold-card limitation, force reset the
                // counter to zero
                stackCount = 0;
            } else {
                // Draw a card and insert to an appropriate position
                card = deck.remove(deck.size() - 1);
                Log.i(TAG, "Player " + who + " draw a card");
                if (who == Player.YOU) {
                    i = Collections.binarySearch(h, card);
                    i = i < 0 ? ~i : i;
                    h.add(i, card);
                    p[who].open = (p[who].open & MASK_BEGIN_TO_I(i))
                            | (p[who].open & MASK_I_TO_END(i)) << 1;
                } else {
                    i = h.size();
                    h.add(card);
                }

                p[who].recent = null;
                if (deck.isEmpty()) {
                    // Re-use the used cards if no more cards in deck
                    Log.i(TAG, "Re-use the used cards");
                    while (!used.isEmpty()) {
                        card = used.remove(used.size() - 1);
                        deck.add(card);
                        --colorAnalysis[card.color.ordinal()];
                        --contentAnalysis[card.content.ordinal()];
                    }
                    Collections.shuffle(deck, gen);
                }
            }

            if (stackCount == 0) {
                // Update the legality binary when necessary
                var wld = 0x30000000000000L;
                var clr = 0x1fffL << 13 * (lastColor().ordinal() - 1);
                var cnt = 0x8004002001L << recent[3].card.content.ordinal();
                legality = wld | clr | (recent[3].card.isWild() ? 0 : cnt);
            }
        }

        return i;
    }

    /**
     * Check whether the specified card is legal to play. It's legal only when
     * it's wild, or it has the same color/content to the previous played card.
     *
     * @param card Check which card's legality.
     * @return Whether the specified card is legal to play.
     */
    public boolean isLegalToPlay(Card card) {
        return ((legality >> card.id) & 0x01L) == 0x01L;
    }

    /**
     * @return How many legal cards (the cards that can be played legally)
     * in now player's hand.
     */
    public int legalCardsCount4NowPlayer() {
        int count = 0;

        for (Card card : p[now].hand) {
            if (isLegalToPlay(card)) {
                ++count;
            }
        }

        return count;
    }

    /**
     * Call this function when someone needs to play a card. The played card
     * replaces the "previous played card", and the original "previous played
     * card" becomes a used card at the same time.
     * <p>
     * NOTE: Before calling this function, you must call isLegalToPlay(Card*)
     * function at first to check whether the specified card is legal to play.
     * This function will play the card directly without checking the legality.
     *
     * @param who   Who plays a card. Must be one of the following values:
     *              Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     * @param index Play which card. Pass the corresponding card's index of the
     *              specified player's hand cards.
     * @param color Optional, available when the card to play is a wild card.
     *              Pass the specified following legal color.
     * @return Reference of the played card.
     */
    public Card play(int who, int index, Color color) {
        Card card = null;

        if (0 <= who && who < 4) {
            var h = p[who].hand;
            int size = h.size();

            if (0 <= index && index < size) {
                card = h.remove(index);
                if (card.isWild()) {
                    String[] p = {"", "[R]", "[B]", "[G]", "[Y]"};
                    String name = p[color.ordinal()] + card.name;
                    Log.i(TAG, "Player " + who + " played " + name);
                } else {
                    color = card.color;
                    Log.i(TAG, "Player " + who + " played " + card.name);
                }

                if (card.isWild()) {
                    // When a wild card is played, register the specified
                    // following legal color as the player's strong color.
                    // Specially, in +2/+4 stack rule, Wild +4 cards will
                    // lose their "change color" ability, and cannot be
                    // challenged. So when someone played a Wild +4 card
                    // in this rule, strong color will not be registered.
                    if (stackRule != 2 || card.content != WILD_DRAW4) {
                        p[who].strongColor = color;
                        p[who].strongCount = 1 + size / 3;
                        if (color == p[who].weakColor) {
                            // Strong color cannot also be weak color
                            p[who].weakColor = NONE;
                        }
                    }
                } else if (card.color == p[who].strongColor) {
                    // Played a card that matches the registered
                    // strong color, strong counter counts down
                    if (--p[who].strongCount == 0) {
                        p[who].strongColor = NONE;
                    }
                } else if (p[who].strongCount >= size) {
                    // Correct the value of strong counter when necessary
                    p[who].strongCount = size - 1;
                }

                // Update stack counter when necessary
                if (card.content == WILD_DRAW4 && stackRule == 2) {
                    stackCount += 4;
                } else if (card.content == DRAW2 && stackRule != 0) {
                    stackCount += 2;
                }

                // Other updates
                p[who].open = (p[who].open & MASK_BEGIN_TO_I(index))
                        | (p[who].open & MASK_I_TO_END(index + 1)) >> 1;
                p[who].recent = card;
                for (int i = 0; i < 4; ++i) {
                    if (i > 0) {
                        recent[i - 1].card = recent[i].card;
                        recent[i - 1].color = recent[i].color;
                    } else if (recent[i].card != null) {
                        used.add(recent[i].card);
                    }
                }
                recent[3].card = card;
                recent[3].color = color;
                ++colorAnalysis[card.color.ordinal()];
                ++contentAnalysis[card.content.ordinal()];

                // Update the legality binary
                if (stackCount < 1) {
                    var wld = 0x30000000000000L;
                    var clr = 0x1fffL << 13 * (lastColor().ordinal() - 1);
                    var cnt = 0x8004002001L << card.content.ordinal();
                    legality = wld | clr | (card.isWild() ? 0 : cnt);
                } else if (stackRule == 1) {
                    legality = 0x8004002001L << DRAW2.ordinal();
                } else {
                    var wld = 0x20000000000000L;
                    var clr = 0x1L << DRAW2.ordinal() << 13 * (lastColor().ordinal() - 1);
                    var cnt = 0x8004002001L << DRAW2.ordinal();
                    legality = wld | (card.isWild() ? clr : cnt);
                }

                if (size == 1) {
                    // Game over, change background & show everyone's hand cards
                    direction = 0;
                    MAKE_PUBLIC(this, Player.COM1);
                    MAKE_PUBLIC(this, Player.COM2);
                    MAKE_PUBLIC(this, Player.COM3);
                    Log.i(TAG, "======= WINNER IS PLAYER " + who + " =======");
                }
            }
        }

        return card;
    }

    /**
     * When you think your previous player used a [wild +4] card illegally,
     * i.e. holding at least one card matching the next-to-last color,
     * call this function to make a challenge.
     *
     * @param whom Challenge whom. Must be one of the following:
     *             Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     * @return True if challenge success, or false if challenge failure.
     */
    public boolean challenge(int whom) {
        boolean result = false;

        if (0 <= whom && whom < 4) {
            MAKE_PUBLIC(this, whom);
            for (Card card : p[whom].hand) {
                if (card.color == next2lastColor()) {
                    result = true;
                    break;
                }
            }
        }

        Log.i(TAG, "Player " + whom + " is challenged. Result = " + result);
        return result;
    }

    /**
     * In 7-0 rule, when someone put down a seven card, then the player must
     * swap hand cards with another player immediately.
     *
     * @param a Who put down the seven card. Must be one of the following:
     *          Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     * @param b Exchange with whom. Must be one of the following:
     *          Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     *          Cannot exchange with yourself.
     */
    public void swap(int a, int b) {
        if (0 <= a && a < 4 && 0 <= b && b < 4 && a != b) {
            Player temp = p[a];
            p[a] = p[b];
            p[b] = temp;
            if (a == Player.YOU) {
                MAKE_PUBLIC(this, b);
                p[a].hand.sort(null);
            } else if (b == Player.YOU) {
                MAKE_PUBLIC(this, a);
                p[b].hand.sort(null);
            }
            Log.i(TAG, "Player " + a + " swapped hand cards with Player " + b);
        }
    }

    /**
     * In 7-0 rule, when a zero card is put down, everyone need to pass the hand
     * cards to the next player.
     */
    public void cycle() {
        int curr = now, next = getNext(), oppo = getOppo(), prev = getPrev();
        Player temp = p[curr];
        p[curr] = p[prev];
        p[prev] = p[oppo];
        p[oppo] = p[next];
        p[next] = temp;
        MAKE_PUBLIC(this, direction);
        p[Player.YOU].hand.sort(null);
        Log.i(TAG, "Everyone passed hand cards to the next player");
    }

    /**
     * RecentInfo Class.
     */
    public static class RecentInfo {
        public Card card = null;
        public Color color = NONE;
    }
}

// E.O.F
