////////////////////////////////////////////////////////////////////////////////
//
// Uno Card Game 4 PC
// Author: Hikari Toyama
// Compile Environment: Qt 5 with Qt Creator
// COPYRIGHT HIKARI TOYAMA, 1992-2027. ALL RIGHTS RESERVED.
//
////////////////////////////////////////////////////////////////////////////////

#ifndef __UNO_HPP_494649FDFA62B3C015120BCB9BE17613__
#define __UNO_HPP_494649FDFA62B3C015120BCB9BE17613__

#include <ctime>
#include <random>
#include <QDebug>
#include <QImage>
#include <vector>
#include <cstring>
#include "Card.hpp"
#include "Color.hpp"
#include <algorithm>
#include "Player.hpp"
#include "Content.hpp"

typedef const char* String;
#define ERR "One or more image resources are broken. Re-install this app."

/**
 * RecentInfo Class.
 */
class RecentInfo {
public:
    Card* card = nullptr;
    Color color = NONE;
};

/**
 * Uno Runtime Class (Singleton).
 */
class Uno {
private:
    /**
     * Game players.
     */
    Player p[4];

    /**
     * Card back image resource.
     */
    QImage backImage;

    /**
     * Background image resource (for welcome screen).
     */
    QImage bgWelcome;

    /**
     * Background image resource (Direction: COUNTERCLOCKWISE).
     */
    QImage bgCounter;

    /**
     * Background image resource (Direction: CLOCKWISE).
     */
    QImage bgClockwise;

    /**
     * Image resources for wild cards.
     */
    QImage wildImage[5];

    /**
     * Image resources for wild +4 cards.
     */
    QImage wild4Image[5];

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
    long long legality;

    /**
     * Card map. table[i] stores the card instance of id number i.
     */
    std::vector<Card> table;

    /**
     * Card deck (ready to use).
     */
    std::vector<Card*> deck;

    /**
     * Used cards.
     */
    std::vector<Card*> used;

    /**
     * Recent played cards.
     */
    RecentInfo recent[4];

    /**
     * Random generator.
     */
    std::mt19937 gen;

    /**
     * Access colorAnalysis[A] to get how many cards in color A are used.
     * Access contentAnalysis[B] to get how many cards in content B are used.
     */
    int colorAnalysis[5], contentAnalysis[15];

    /**
     * Singleton, hide default constructor.
     */
    inline Uno() {
        QImage x, y;
        int a, b, i, done, total;
        char pa[] = "resource/front_kw4.png";
        String A[] = { "k", "r", "b", "g", "y" };
        String B[] = { "0", "1", "2", "3", "4", "5",
            "6", "7", "8", "9", "d", "r", "s", "w", "w4" };

        // Preparations
        done = 0;
        total = 120;
        qDebug("Loading... (0%%)");

        // Load card back and background image resources
        backImage = load("resource/back.png", 121, 181);
        bgWelcome = load("resource/bg_welcome.png", 1600, 900);
        bgCounter = load("resource/bg_counter.png", 1600, 900);
        bgClockwise = load("resource/bg_clockwise.png", 1600, 900);
        qDebug("Loading... (%d%%)", 100 * (done += 4) / total);

        // Generate 54 types of cards
        for (i = 0; i < 54; ++i) {
            a = i < 52 ? i / 13 + 1 : 0;
            b = i < 52 ? i % 13 : i - 39;
            snprintf(pa, sizeof(pa), "resource/front_%s%s.png", A[a], B[b]);
            x = load(pa, 121, 181);
            snprintf(pa, sizeof(pa), "resource/dark_%s%s.png", A[a], B[b]);
            y = load(pa, 121, 181);
            table.push_back(Card(x, y, Color(a), Content(b)));
            qDebug("Loading... (%d%%)", 100 * (done += 2) / total);
        }

        // Load colored wild & wild +4 image resources
        wildImage[0] = table[39 + WILD].image;
        wild4Image[0] = table[39 + WILD_DRAW4].image;
        for (i = 1; i < 5; ++i) {
            snprintf(pa, sizeof(pa), "resource/front_%sw.png", A[i]);
            wildImage[i] = load(pa, 121, 181);
            snprintf(pa, sizeof(pa), "resource/front_%sw4.png", A[i]);
            wild4Image[i] = load(pa, 121, 181);
            qDebug("Loading... (%d%%)", 100 * (done += 2) / total);
        }

        // Initialize other members
        initialCards = 7;
        now = Player::YOU;
        level = LEVEL_EASY;
        gameMode = MODE_NORMAL;
        memset(colorAnalysis, 0, 5 * sizeof(int));
        memset(contentAnalysis, 0, 15 * sizeof(int));
        legality = stackCount = stackRule = forcePlayRule = direction = 0;
    }

    /**
     * Load a image file, and resize to the specified size.
     *
     * @param path Load which image file.
     * @param w    Resize to how many pixels of width.
     * @param h    Resize to how many pixels of height.
     * @return Instance of the loaded image.
     */
    inline static QImage load(String path, int w = 0, int h = 0) {
        QImage img;

        if (!img.load(path)) {
            throw ERR;
        }

        if ((w | h) != 0 && (img.width() != w || img.height() != h)) {
            img = img.scaled(w, h);
        }

        return img;
    }

    /**
     * Fake C++ Macro
     * <code>
     * #define MASK_BEGIN_TO_I(i) (~(0xffffffffU << (i)))
     * </code>
     */
    inline static unsigned MASK_BEGIN_TO_I(int i) {
        return ~(0xffffffffU << i);
    }

    /**
     * Fake C++ Macro
     * <code>
     * #define MASK_I_TO_END(i) (0xffffffffU << (i))
     * </code>
     */
    inline static unsigned MASK_I_TO_END(int i) {
        return 0xffffffffU << i;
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
    inline static void MAKE_PUBLIC(Uno* u, int p) {
        Player* pl = u->getPlayer(p);
        std::sort(pl->hand.begin(), pl->hand.end());
        pl->open = MASK_BEGIN_TO_I(pl->getHandSize());
    }

public:
    /**
     * Easy level ID.
     */
    static const int LEVEL_EASY = 0;

    /**
     * Hard level ID.
     */
    static const int LEVEL_HARD = 1;

    /**
     * Normal mode.
     */
    static const int MODE_NORMAL = 0;

    /**
     * 2vs2 mode.
     */
    static const int MODE_2VS2 = 1;

    /**
     * 7-0 mode.
     */
    static const int MODE_7_0 = 2;

    /**
     * Direction value (clockwise).
     */
    static const int DIR_LEFT = 1;

    /**
     * Direction value (counterclockwise).
     */
    static const int DIR_RIGHT = 3;

    /**
     * In this application, everyone can hold 26 cards at most.
     */
    static const int MAX_HOLD_CARDS = 26;

    /**
     * @return Reference of our singleton.
     */
    inline static Uno* getInstance() {
        static Uno instance;
        return &instance;
    }

    /**
     * @param who Get which player's instance. Must be one of the following:
     *            Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     * @return Specified player's instance.
     */
    inline Player* getPlayer(int who) {
        return &p[who & 0x03];
    }

    /**
     * @param whom Get whose hand cards.
     * @return Same as this->getPlayer(whom)->getHand().
     */
    inline const std::vector<Card*>& getHandOf(int whom) {
        return p[whom & 0x03].hand;
    }

    /**
     * @return Card back image resource.
     */
    inline const QImage& getBackImage() {
        return backImage;
    }

    /**
     * @return Background image resource in current direction.
     */
    inline const QImage& getBackground() {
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
    inline const QImage& getColoredWildImage(Color color) {
        return wildImage[color];
    }

    /**
     * When a player played a Wild +4 card and specified a following legal
     * color, get the corresponding color-filled image here, and show it in
     * recent card area.
     *
     * @param color The Wild +4 image with which color filled you want to get.
     * @return Corresponding color-filled image.
     */
    inline const QImage& getColoredWildDraw4Image(Color color) {
        return wild4Image[color];
    }

    /**
     * @return Player in turn. Must be one of the following:
     * Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     */
    inline int getNow() {
        return now;
    }

    /**
     * @return &this->p[this->getNow()].
     */
    inline Player* getCurrPlayer() {
        return &p[getNow()];
    }

    /**
     * Switch to next player's turn.
     *
     * @return Player in turn after switched. Must be one of the following:
     * Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     */
    inline int switchNow() {
        return (now = (now + direction) % 4);
    }

    /**
     * @return Current player's next player. Must be one of the following:
     * Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     */
    inline int getNext() {
        return (now + direction) % 4;
    }

    /**
     * @return &this->p[this->getNext()].
     */
    inline Player* getNextPlayer() {
        return &p[getNext()];
    }

    /**
     * @return Current player's opposite player. Must be one of the following:
     * Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     */
    inline int getOppo() {
        return now ^ 0x02;
    }

    /**
     * @return &this->p[this->getOppo()].
     */
    inline Player* getOppoPlayer() {
        return &p[getOppo()];
    }

    /**
     * @return Current player's previous player. Must be one of the following:
     * Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     */
    inline int getPrev() {
        return (4 + now - direction) % 4;
    }

    /**
     * @return &this->p[this->getPrev()].
     */
    inline Player* getPrevPlayer() {
        return &p[getPrev()];
    }

    /**
     * @return Current level (LEVEL_EASY / LEVEL_HARD).
     */
    inline int getLevel() {
        return level;
    }

    /**
     * @param level Must be LEVEL_EASY or LEVEL_HARD.
     */
    inline void setLevel(int level) {
        if (level == LEVEL_EASY || level == LEVEL_HARD) {
            this->level = level;
        }
    }

    /**
     * @return Current game mode (MODE_NORMAL / MODE_2VS2 / MODE_7_0).
     */
    inline int getGameMode() {
        return gameMode;
    }

    /**
     * @param mode Must be MODE_NORMAL, MODE_2VS2 or MODE_7_0.
     */
    inline void setGameMode(int mode) {
        if (mode == MODE_NORMAL || mode == MODE_2VS2 || mode == MODE_7_0) {
            gameMode = mode;
        }
    }

    /**
     * Switch current action sequence. The value of [direction] will be
     * switched between DIR_LEFT and DIR_RIGHT.
     */
    inline void switchDirection() {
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
    inline int getStackRule() {
        return stackRule;
    }

    /**
     * @param rule 0: No cards can be stacked.
     *             1: Only +2 cards can be stacked.
     *             2: +2 & +4 cards can be stacked.
     */
    inline void setStackRule(int rule) {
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
    inline int getStackCount() {
        return stackCount;
    }

    /**
     * @return How many initial cards for everyone in each game.
     */
    inline int getInitialCards() {
        return initialCards;
    }

    /**
     * @param initialCards Support 5~20.
     */
    inline void setInitialCards(int initialCards) {
        if (5 <= initialCards && initialCards <= 20) {
            this->initialCards = initialCards;
        }
    }

    /**
     * Add an initial card for everyone.
     * Initial cards can be increased to 20 at most.
     */
    inline void increaseInitialCards() {
        if (++initialCards > 20) {
            initialCards = 20;
        }
    }

    /**
     * Remove an initial card for everyone.
     * Initial cards can be decreased to 5 at least.
     */
    inline void decreaseInitialCards() {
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
    inline int getForcePlayRule() {
        return forcePlayRule;
    }

    /**
     * @param rule 0: When you draw a playable card, you must keep it in hand.
     *             1: When you draw a playable card, choose to play it or not.
     *             2: When you draw a playable card, you must play it.
     */
    inline void setForcePlayRule(int rule) {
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
    inline Card* findCard(Color color, Content content) {
        return color != NONE && content < WILD
            ? &table[13 * (color - 1) + content]
            : color == NONE && content >= WILD
            ? &table[39 + content]
            : nullptr;
    }

    /**
     * @return How many cards in deck (haven't been used yet).
     */
    inline int getDeckCount() {
        return int(deck.size());
    }

    /**
     * @return How many cards have been used.
     */
    inline int getUsedCount() {
        return int(used.size())
            + (recent[0].card != nullptr ? 1 : 0)
            + (recent[1].card != nullptr ? 1 : 0)
            + (recent[2].card != nullptr ? 1 : 0)
            + (recent[3].card != nullptr ? 1 : 0);
    }

    /**
     * @return Info of recent played cards. An array of RecentInfo objects
     * will be returned. Access getRecentInfo()[3] for the info of the last
     * played card, and getRecentInfo()[2] for the info of the next-to-last
     * played card, etc.
     */
    inline const RecentInfo* getRecentInfo() {
        return recent;
    }

    /**
     * @return Color of the last played card.
     */
    inline Color lastColor() {
        return recent[3].color;
    }

    /**
     * @return Color of the next-to-last played card.
     */
    inline Color next2lastColor() {
        return recent[2].color;
    }

    /**
     * Access colorAnalysis[A] to get how many cards in color A are used.
     *
     * @param A Provide the parameter A.
     * @return Value of colorAnalysis[A].
     */
    inline int getColorAnalysis(Color A) {
        return colorAnalysis[A];
    }

    /**
     * Access contentAnalysis[B] to get how many cards in content B are used.
     *
     * @param B Provide the parameter B.
     * @return Value of contentAnalysis[B].
     */
    inline int getContentAnalysis(Content B) {
        return contentAnalysis[B];
    }

    /**
     * Start a new Uno game. Shuffle cards, let everyone draw 7 cards,
     * then determine our start card.
     */
    inline void start() {
        int i, j;
        Card* card;
        unsigned seed;

        // Reset direction
        direction = DIR_LEFT;

        // In +2 stack rule, reset the stack counter
        stackCount = 0;

        // Clear analysis data
        memset(colorAnalysis, 0, 5 * sizeof(int));
        memset(contentAnalysis, 0, 15 * sizeof(int));

        // Clear card deck, used card deck, recent played cards,
        // everyone's hand cards, and everyone's strong/weak colors
        deck.clear();
        used.clear();
        for (i = 0; i < 4; ++i) {
            recent[i].card = nullptr;
            recent[i].color = NONE;
            p[i].open = 0x00;
            p[i].hand.clear();
            p[i].weakColor = NONE;
            p[i].strongColor = NONE;
        }

        // Generate a temporary sequenced card deck
        for (i = 0; i < 54; ++i) {
            card = &table[i];
            switch (card->content) {
            case WILD:
            case WILD_DRAW4:
                deck.push_back(card);
                deck.push_back(card);
                deck.push_back(card);
                deck.push_back(card);
                break;

            case NUM0:
                deck.push_back(card);
                break;

            default:
                deck.push_back(card);
                deck.push_back(card);
                break;
            }
        }

        // Shuffle cards
        gen.seed(seed = unsigned(time(nullptr)));
        std::shuffle(deck.begin(), deck.end(), gen);

        // Determine a start card as the previous played card
        do {
            card = deck.back();
            deck.pop_back();
            if (card->isWild()) {
                // Start card cannot be a wild card, so return it
                // to the bottom of card deck and pick another card
                deck.insert(deck.begin(), card);
            } else {
                // Any non-wild card can be start card, start card determined
                recent[3].card = card;
                recent[3].color = card->color;
                ++contentAnalysis[card->content];
                ++colorAnalysis[card->color];
            }
        } while (recent[3].card == nullptr);

        // Let everyone draw initial cards
        for (i = 0; i < initialCards; ++i) {
            for (j = 0; j < 4; ++j) {
                draw(j, /* force */ true);
            }
        }

        // Specify dealer
        now = gen() % 4;
        qDebug("Game %u starts with %s", seed, card->name);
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
    inline int draw(int who, bool force) {
        Card* card;
        int i = -1;

        if (0 <= who && who < 4) {
            auto& h = p[who].hand;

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
                card = deck.back();
                deck.pop_back();
                qDebug("Player %d draw a card", who);
                if (who == Player::YOU) {
                    i = std::upper_bound(h.begin(), h.end(), card) - h.begin();
                    h.insert(h.begin() + i, card);
                    p[who].open = (p[who].open & MASK_BEGIN_TO_I(i))
                        | (p[who].open & MASK_I_TO_END(i)) << 1;
                } else {
                    i = int(h.size());
                    h.push_back(card);
                }

                p[who].recent = nullptr;
                if (deck.empty()) {
                    // Re-use the used cards if no more cards in deck
                    qDebug("Re-use the used cards");
                    while (!used.empty()) {
                        card = used.back();
                        used.pop_back();
                        deck.push_back(card);
                        --colorAnalysis[card->color];
                        --contentAnalysis[card->content];
                    }
                    std::shuffle(deck.begin(), deck.end(), gen);
                }
            }

            if (stackCount == 0) {
                // Update the legality binary when necessary
                auto wld = 0x30000000000000LL;
                auto clr = 0x1fffLL << 13 * (lastColor() - 1);
                auto cnt = 0x8004002001LL << recent[3].card->content;
                legality = wld | clr | (recent[3].card->isWild() ? 0 : cnt);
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
    inline bool isLegalToPlay(Card* card) {
        return ((legality >> card->id) & 0x01LL) == 0x01LL;
    }

    /**
     * @return How many legal cards (the cards that can be played legally)
     * in now player's hand.
     */
    inline int legalCardsCount4NowPlayer() {
        int count = 0;

        for (Card* card : p[now].hand) {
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
    inline Card* play(int who, int index, Color color) {
        Card* card = nullptr;

        if (0 <= who && who < 4) {
            auto& h = p[who].hand;
            int size = int(h.size());

            if (0 <= index && index < size) {
                card = h[index];
                h.erase(h.begin() + index);
                if (card->isWild()) {
                    static String p[] = { "", "[R]", "[B]", "[G]", "[Y]" };
                    qDebug("Player %d played %s%s", who, p[color], card->name);
                } else {
                    color = card->color;
                    qDebug("Player %d played %s", who, card->name);
                }

                if (card->isWild()) {
                    // When a wild card is played, register the specified
                    // following legal color as the player's strong color.
                    // Specially, in +2/+4 stack rule, Wild +4 cards will
                    // lose their "change color" ability, and cannot be
                    // challenged. So when someone played a Wild +4 card
                    // in this rule, strong color will not be registered.
                    if (stackRule != 2 || card->content != WILD_DRAW4) {
                        p[who].strongColor = color;
                        p[who].strongCount = 1 + size / 3;
                        if (color == p[who].weakColor) {
                            // Strong color cannot also be weak color
                            p[who].weakColor = NONE;
                        }
                    }
                } else if (card->color == p[who].strongColor) {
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
                if (card->content == WILD_DRAW4 && stackRule == 2) {
                    stackCount += 4;
                } else if (card->content == DRAW2 && stackRule != 0) {
                    stackCount += 2;
                }

                // Other updates
                p[who].open = (p[who].open & MASK_BEGIN_TO_I(index))
                    | (p[who].open & MASK_I_TO_END(index + 1)) >> 1;
                p[who].recent = card;
                for (int i = 0; i < 4; ++i) {
                    if (i > 0) {
                        recent[i - 1] = recent[i];
                    } else if (recent[i].card != nullptr) {
                        used.push_back(recent[i].card);
                    }
                }
                recent[3].card = card;
                recent[3].color = color;
                ++colorAnalysis[card->color];
                ++contentAnalysis[card->content];

                // Update the legality binary
                if (stackCount < 1) {
                    auto wld = 0x30000000000000LL;
                    auto clr = 0x1fffLL << 13 * (lastColor() - 1);
                    auto cnt = 0x8004002001LL << card->content;
                    legality = wld | clr | (card->isWild() ? 0 : cnt);
                } else if (stackRule == 1) {
                    legality = 0x8004002001LL << DRAW2;
                } else {
                    auto wld = 0x20000000000000LL;
                    auto clr = 0x1LL << DRAW2 << 13 * (lastColor() - 1);
                    auto cnt = 0x8004002001LL << DRAW2;
                    legality = wld | (card->isWild() ? clr : cnt);
                }

                if (size == 1) {
                    // Game over, change background & show everyone's hand cards
                    direction = 0;
                    MAKE_PUBLIC(this, Player::COM1);
                    MAKE_PUBLIC(this, Player::COM2);
                    MAKE_PUBLIC(this, Player::COM3);
                    qDebug("======= WINNER IS PLAYER %d =======", who);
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
    inline bool challenge(int whom) {
        bool result = false;

        if (0 <= whom && whom < 4) {
            MAKE_PUBLIC(this, whom);
            for (Card* card : p[whom].hand) {
                if (card->color == next2lastColor()) {
                    result = true;
                    break;
                }
            }
        }

        qDebug("Player %d is challenged. Result = %d", whom, result);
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
    inline void swap(int a, int b) {
        if (0 <= a && a < 4 && 0 <= b && b < 4 && a != b) {
            Player temp = p[a];
            p[a] = p[b];
            p[b] = temp;
            if (a == Player::YOU) {
                MAKE_PUBLIC(this, b);
                std::sort(p[a].hand.begin(), p[a].hand.end());
            } else if (b == Player::YOU) {
                MAKE_PUBLIC(this, a);
                std::sort(p[b].hand.begin(), p[b].hand.end());
            }
            qDebug("Player %d swapped hand cards with Player %d", a, b);
        }
    }

    /**
     * In 7-0 rule, when a zero card is put down, everyone need to pass the hand
     * cards to the next player.
     */
    inline void cycle() {
        int curr = now, next = getNext(), oppo = getOppo(), prev = getPrev();
        Player temp = p[curr];
        p[curr] = p[prev];
        p[prev] = p[oppo];
        p[oppo] = p[next];
        p[next] = temp;
        MAKE_PUBLIC(this, direction);
        std::sort(p[Player::YOU].hand.begin(), p[Player::YOU].hand.end());
        qDebug("Everyone passed hand cards to the next player");
    }
};

#endif // __UNO_HPP_494649FDFA62B3C015120BCB9BE17613__

// E.O.F
