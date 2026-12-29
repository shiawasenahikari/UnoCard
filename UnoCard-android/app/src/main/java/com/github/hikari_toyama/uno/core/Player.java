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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Store a Uno player's real-time information,
 * such as hand cards, and recent played card.
 */
public class Player {
    /**
     * Your player ID.
     */
    public static final int YOU = 0;

    /**
     * WEST's player ID.
     */
    public static final int COM1 = 1;

    /**
     * NORTH's player ID.
     */
    public static final int COM2 = 2;

    /**
     * EAST's player ID.
     */
    public static final int COM3 = 3;

    /**
     * Hand cards.
     */
    final List<Card> hand = new ArrayList<>();

    /**
     * Recent played card. If the player drew one or more cards in their last
     * action, this member will be nullptr.
     */
    Card recent = null;

    /**
     * Strong color and weak color.
     */
    Color strongColor = NONE, weakColor = NONE;

    /**
     * How many dangerous cards (cards in strong color) in hand. THIS IS AN
     * ESTIMATED VALUE, NOT A REAL VALUE! This value is estimated by player's
     * actions, such as which color this player selected when playing a wild
     * card, and how many dangerous cards are played after that wild card.
     */
    int strongCount = 0;

    /**
     * This binary values shows the visibility of your cards. The card of
     * hand[i] is known by you when 0x01 == ((open >> i) & 0x01).
     */
    int open = 0;

    /**
     * @return This player's all hand cards.
     */
    public List<Card> getHand() {
        return Collections.unmodifiableList(hand);
    }

    /**
     * Calculate the total score of this player's hand cards. According to the
     * official rule, Wild Cards are worth 50 points, Action Cards are worth 20
     * points, and Number Cards are worth points that equals to the number.
     *
     * @return Score of this player's hand cards.
     */
    public int getHandScore() {
        int score = 0;

        for (Card card : hand) {
            switch (card.content) {
                case WILD:
                case WILD_DRAW4:
                    score += 50;
                    break;

                case REV:
                case SKIP:
                case DRAW2:
                    score += 20;
                    break;

                default: // Number Cards
                    score += card.content.ordinal();
                    break;
            }
        }

        return score;
    }

    /**
     * @return How many cards in this player's hand.
     */
    public int getHandSize() {
        return hand.size();
    }

    /**
     * @return This player's recent played card, or nullptr if this player drew
     * one or more cards in their previous action.
     */
    public Card getRecent() {
        return recent;
    }

    /**
     * When this player played a wild card, record the color specified, as this
     * player's strong color. The strong color will be remembered until this
     * player played a number of card matching that color. You can use this
     * value to defend this player's UNO dash.
     *
     * @return This player's strong color, or Color::NONE if no available
     * strong color.
     */
    public Color getStrongColor() {
        return strongColor;
    }

    /**
     * When this player draw a card in action, record the previous played card's
     * color, as this player's weak color. What this player did means that this
     * player probably do not have cards in that color. You can use this value
     * to defend this player's UNO dash.
     *
     * @return This player's weak color, or Color::NONE if no available weak
     * color.
     */
    public Color getWeakColor() {
        return weakColor;
    }

    /**
     * Check whether this player's hand cards are known by you, i.e. the unique
     * non-AI player. In 7-0 rule, when a seven or zero card is put down, and
     * your hand cards are transferred to someone else (for example, A), then
     * A's all hand cards are known by you.
     *
     * @param index Index of the card to check (0 ~ this->hand.size() - 1).
     *              If you pass -1, check all hand cards.
     * @return Whether this player's specified card is known by you. If index is
     * -1, this function will return true only when ALL OF THIS PLAYER'S HAND
     * CARDS are known by you.
     */
    public boolean isOpen(int index) {
        return index < 0
                ? open == (~(0xffffffff << hand.size()))
                : 0x01 == (0x01 & (open >> index));
    }
}

// E.O.F
