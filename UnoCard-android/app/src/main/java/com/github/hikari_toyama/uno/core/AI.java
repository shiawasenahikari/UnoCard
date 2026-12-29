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
import static com.github.hikari_toyama.uno.core.Color.RED;
import static com.github.hikari_toyama.uno.core.Content.NUM0;
import static com.github.hikari_toyama.uno.core.Content.NUM7;
import static com.github.hikari_toyama.uno.core.Content.WILD;
import static com.github.hikari_toyama.uno.core.Content.WILD_DRAW4;

import android.util.Pair;

import java.util.TreeMap;

/**
 * AI Strategies.
 */
public class AI {
    /**
     * Record the priorities of your candidates. Used by hard AI.
     */
    static final TreeMap<Integer, Card> candidates = new TreeMap<>();

    /**
     * Evaluate which color is the best for current player. In our evaluation
     * system, zero cards / reverse cards are worth 2 points, non-zero number
     * cards are worth 4 points, and skip / draw two cards are worth 5 points.
     * Finally, the color which contains the worthiest cards becomes the best
     * color.
     *
     * @return Current player's best color.
     */
    public static Color calcBestColor4NowPlayer() {
        Uno uno = Uno.instance;
        Color bestColor = NONE;
        Player next = uno.getNextPlayer();
        Player oppo = uno.getOppoPlayer();
        Player prev = uno.getPrevPlayer();
        Color nextWeak = next.getWeakColor();
        Color oppoWeak = oppo.getWeakColor();
        Color prevWeak = prev.getWeakColor();
        Color nextStrong = next.getStrongColor();
        Color oppoStrong = oppo.getStrongColor();
        Color prevStrong = prev.getStrongColor();
        boolean nextIsUno = next.getHandSize() == 1;
        boolean oppoIsUno = next.getHandSize() == 1;
        boolean prevIsUno = next.getHandSize() == 1;
        boolean is2vs2 = uno.getGameMode() == Uno.MODE_2VS2;

        // When defensing UNO dash, use others' weak color as your best color
        if (nextIsUno && nextWeak != NONE) {
            bestColor = nextWeak;
        } else if (oppoIsUno && oppoWeak != NONE && !is2vs2) {
            bestColor = oppoWeak;
        } else if (prevIsUno && prevWeak != NONE) {
            bestColor = prevWeak;
        } else if (is2vs2
                && oppoStrong != NONE
                && oppo.getHandSize() <= uno.getCurrPlayer().getHandSize()) {
            bestColor = oppoStrong;
        } else {
            int[] score = {0, 0, 0, 0, 0};

            for (Card card : uno.getHandOf(uno.getNow())) {
                switch (card.content) {
                    case WILD:
                    case WILD_DRAW4:
                        break;

                    case REV:
                    case NUM0:
                        score[card.color.ordinal()] += 2;
                        break;

                    case SKIP:
                    case DRAW2:
                        score[card.color.ordinal()] += 5;
                        break;

                    default:
                        score[card.color.ordinal()] += 4;
                        break;
                }
            }

            // Calculate the best color
            for (int i = 1; i < 5; ++i) {
                if (score[i] > score[bestColor.ordinal()]) {
                    bestColor = Color.values()[i];
                }
            }

            if (bestColor == NONE) {
                // Only wild cards in hand
                // Use others' weak color as your best color
                if (prevWeak != NONE) {
                    bestColor = prevWeak;
                } else if (oppoWeak != NONE && !is2vs2) {
                    bestColor = oppoWeak;
                } else if (nextWeak != NONE) {
                    bestColor = nextWeak;
                } else {
                    bestColor = RED;
                }
            }
        }

        // Determine your best color in dangerous cases. Be careful of the
        // conflict with other opponents' strong colors.
        while ((nextIsUno && bestColor == nextStrong)
                || (oppoIsUno && bestColor == oppoStrong && !is2vs2)
                || (prevIsUno && bestColor == prevStrong)) {
            bestColor = Color.values()[bestColor.ordinal() % 4 + 1];
        }

        return bestColor;
    }

    /**
     * In 7-0 rule, when a seven card is put down, the player must swap hand
     * cards with another player immediately. This API returns that swapping
     * with whom is the best answer for current player.
     *
     * @return Current player swaps with whom. Must be one of the following:
     * Player::YOU, Player::COM1, Player::COM2, Player::COM3.
     */
    public static int calcBestSwapTarget4NowPlayer() {
        int target;
        Uno uno = Uno.instance;
        Player next = uno.getNextPlayer();
        Player oppo = uno.getOppoPlayer();
        Player prev = uno.getPrevPlayer();
        var hand = uno.getHandOf(uno.getNow());

        if (next.getHandSize() == 1) {
            target = uno.getNext();
        } else if (prev.getHandSize() == 1) {
            target = uno.getPrev();
        } else if (oppo.getHandSize() == 1) {
            target = uno.getOppo();
        } else if (prev.getStrongColor() == uno.lastColor()) {
            target = uno.getPrev();
        } else if (oppo.getStrongColor() == uno.lastColor()) {
            target = uno.getOppo();
        } else {
            target = uno.getNext();
        }

        if (hand.size() == 1
                && target == uno.getNext()
                && uno.isLegalToPlay(hand.get(0))) {
            // Do not swap with your next player when your final card is a legal
            // card. This will make your next player win the game.
            target = uno.getPrev();
        }

        return target;
    }

    /**
     * AI strategies of determining if it's necessary to challenge previous
     * player's [wild +4] card's legality.
     *
     * @return True if it's necessary to make a challenge.
     */
    public static boolean needToChallenge() {
        Uno uno = Uno.instance;
        Color lastColor = uno.lastColor();
        Color next2lastColor = uno.next2lastColor();
        int s1 = uno.getNextPlayer().getHandSize();
        int s2 = uno.getCurrPlayer().getHandSize();

        // Challenge when defending my UNO dash
        // Challenge when I have 10 or more cards already
        // Challenge when previous player holds 10 or more cards
        // Challenge when legal color has not been changed
        return s1 == 1 || Math.max(s1, s2) >= 10 || lastColor == next2lastColor;
    }

    /**
     * AI Strategies (Difficulty: EASY). Analyze current player's hand cards,
     * and calculate which is the best card to play out.
     *
     * @return A pair of value. The first value tells the index of the best
     * card to play (-1 if no appropriate card), the second value tells the
     * following legal color.
     */
    public static Pair<Integer, Color> easyAI_bestCardIndex4NowPlayer() {
        Card card;
        Uno uno = Uno.instance;
        int yourSize, nextSize;
        int oppoSize, prevSize;
        Color bestColor, lastColor;
        int i, i0, i7, iBest, matches;
        int iNM, iRV, iSK, iDW, iWD, iWD4;
        Player next = uno.getNextPlayer();
        Player oppo = uno.getOppoPlayer();
        Player prev = uno.getPrevPlayer();
        var hand = uno.getHandOf(uno.getNow());
        Color nextStrong = next.getStrongColor();
        Color oppoStrong = oppo.getStrongColor();
        Color prevStrong = prev.getStrongColor();

        yourSize = hand.size();
        if (yourSize == 1) {
            // Only one card remained. Play it when it's legal.
            return uno.isLegalToPlay(hand.get(0))
                    ? new Pair<>(0, hand.get(0).color)
                    : new Pair<>(-1, uno.lastColor());
        }

        lastColor = uno.lastColor();
        bestColor = calcBestColor4NowPlayer();
        iBest = i0 = i7 = iNM = iRV = iSK = iDW = iWD = iWD4 = -1;
        for (i = matches = 0; i < yourSize; ++i) {
            // Index of any kind
            card = hand.get(i);
            if (card.color == lastColor) {
                ++matches;
            }

            if (uno.isLegalToPlay(card)) {
                switch (card.content) {
                    case DRAW2:
                        if (iDW < 0 || card.color == bestColor)
                            iDW = i;
                        break;

                    case SKIP:
                        if (iSK < 0 || card.color == bestColor)
                            iSK = i;
                        break;

                    case REV:
                        if (iRV < 0 || card.color == bestColor)
                            iRV = i;
                        break;

                    case WILD:
                        iWD = i;
                        break;

                    case WILD_DRAW4:
                        iWD4 = i;
                        break;

                    case NUM7:
                        if (uno.getGameMode() == Uno.MODE_7_0) {
                            if (i7 < 0 || card.color == bestColor)
                                i7 = i;
                            break;
                        } // fallthrough

                    case NUM0:
                        if (uno.getGameMode() == Uno.MODE_7_0) {
                            if (i0 < 0 || card.color == bestColor)
                                i0 = i;
                            break;
                        } // fallthrough

                    default:
                        if (iNM < 0 || card.color == bestColor)
                            iNM = i;
                        break;
                }
            }
        }

        // Decision tree
        nextSize = next.getHandSize();
        oppoSize = oppo.getHandSize();
        prevSize = prev.getHandSize();
        if (nextSize == 1) {
            // Strategies when your next player remains only one card.
            // Firstly consider to use a 7 to steal the UNO, if can't,
            // limit your next player's action as well as you can.
            if (i7 >= 0
                    && (yourSize > 2
                    || (hand.get(1 - i7).content != NUM7
                    && hand.get(1 - i7).content != WILD
                    && hand.get(1 - i7).content != WILD_DRAW4
                    && hand.get(1 - i7).color != hand.get(i7).color)))
                iBest = i7;
            else if (i0 >= 0
                    && (yourSize > 2
                    || (hand.get(1 - i0).content != NUM0
                    && hand.get(1 - i0).content != WILD
                    && hand.get(1 - i0).content != WILD_DRAW4
                    && hand.get(1 - i0).color != hand.get(i0).color)))
                iBest = i0;
            else if (iDW >= 0)
                iBest = iDW;
            else if (iSK >= 0)
                iBest = iSK;
            else if (iRV >= 0)
                iBest = iRV;
            else if (iWD4 >= 0 && matches == 0)
                iBest = iWD4;
            else if (iWD >= 0 && lastColor != bestColor)
                iBest = iWD;
            else if (iWD4 >= 0 && lastColor != bestColor)
                iBest = iWD4;
            else if (iNM >= 0 && hand.get(iNM).color != nextStrong)
                iBest = iNM;
            else if (iWD >= 0 && i7 + i0 > -2)
                iBest = iWD;
        } else if (prevSize == 1) {
            // Strategies when your previous player remains only one card.
            // Consider to use a 0 or 7 to steal the UNO.
            if (i0 >= 0)
                iBest = i0;
            else if (i7 >= 0)
                iBest = i7;
            else if (iNM >= 0 && hand.get(iNM).color != prevStrong)
                iBest = iNM;
            else if (iSK >= 0 && hand.get(iSK).color != prevStrong)
                iBest = iSK;
            else if (iDW >= 0 && hand.get(iDW).color != prevStrong)
                iBest = iDW;
            else if (iWD >= 0 && lastColor != bestColor)
                iBest = iWD;
            else if (iWD4 >= 0 && lastColor != bestColor)
                iBest = iWD4;
            else if (iNM >= 0)
                iBest = iNM;
        } else if (oppoSize == 1) {
            // Strategies when your opposite player remains only one card.
            // Consider to use a 7 to steal the UNO.
            if (i7 >= 0)
                iBest = i7;
            else if (i0 >= 0)
                iBest = i0;
            else if (iNM >= 0 && hand.get(iNM).color != oppoStrong)
                iBest = iNM;
            else if (iRV >= 0 && prevSize > nextSize)
                iBest = iRV;
            else if (iSK >= 0 && hand.get(iSK).color != oppoStrong)
                iBest = iSK;
            else if (iDW >= 0 && hand.get(iDW).color != oppoStrong)
                iBest = iDW;
            else if (iWD >= 0 && lastColor != bestColor)
                iBest = iWD;
            else if (iWD4 >= 0 && lastColor != bestColor)
                iBest = iWD4;
            else if (iNM >= 0)
                iBest = iNM;
        } else {
            // Normal strategies
            if (i0 >= 0 && hand.get(i0).color == prevStrong)
                iBest = i0;
            else if (i7 >= 0
                    && (hand.get(i7).color == prevStrong
                    || hand.get(i7).color == oppoStrong
                    || hand.get(i7).color == nextStrong))
                iBest = i7;
            else if (iRV >= 0
                    && (prevSize > nextSize
                    || prev.getRecent() == null))
                iBest = iRV;
            else if (iNM >= 0)
                iBest = iNM;
            else if (iSK >= 0)
                iBest = iSK;
            else if (iDW >= 0)
                iBest = iDW;
            else if (iRV >= 0)
                iBest = iRV;
            else if (iWD >= 0)
                iBest = iWD;
            else if (iWD4 >= 0)
                iBest = iWD4;
            else if (i0 >= 0
                    && (yourSize > 2
                    || (hand.get(1 - i0).content != NUM0
                    && hand.get(1 - i0).content != WILD
                    && hand.get(1 - i0).content != WILD_DRAW4
                    && hand.get(1 - i0).color != hand.get(i0).color)))
                iBest = i0;
            else if (i7 >= 0)
                iBest = i7;
        }

        return iBest < 0
                ? new Pair<>(iBest, lastColor)
                : hand.get(iBest).isWild()
                ? new Pair<>(iBest, bestColor)
                : new Pair<>(iBest, hand.get(iBest).color);
    }

    /**
     * AI Strategies (Difficulty: HARD). Analyze current player's hand cards,
     * and calculate which is the best card to play.
     *
     * @return A pair of value. The first value tells the index of the best
     * card to play (-1 if no appropriate card), the second value tells the
     * following legal color.
     */
    public static Pair<Integer, Color> hardAI_bestCardIndex4NowPlayer() {
        Card card;
        boolean allWild;
        Uno uno = Uno.instance;
        int yourSize, nextSize;
        int oppoSize, prevSize;
        Color bestColor, lastColor;
        int i, iBest, matches, score;
        int iRV, iSK, iDW, iWD, iWD4;
        Player next = uno.getNextPlayer();
        Player oppo = uno.getOppoPlayer();
        Player prev = uno.getPrevPlayer();
        Color nextWeak = next.getWeakColor();
        var hand = uno.getHandOf(uno.getNow());
        Color nextStrong = next.getStrongColor();
        Color oppoStrong = oppo.getStrongColor();
        Color prevStrong = prev.getStrongColor();

        yourSize = hand.size();
        if (yourSize == 1) {
            // Only one card remained. Play it when it's legal.
            return uno.isLegalToPlay(hand.get(0))
                    ? new Pair<>(0, hand.get(0).color)
                    : new Pair<>(-1, uno.lastColor());
        }

        allWild = true;
        candidates.clear();
        lastColor = uno.lastColor();
        bestColor = calcBestColor4NowPlayer();
        iBest = iRV = iSK = iDW = iWD = iWD4 = -1;
        for (i = matches = 0; i < yourSize; ++i) {
            // Index of any kind
            card = hand.get(i);
            allWild = allWild && card.isWild();
            if (card.color == lastColor) {
                ++matches;
            }

            if (uno.isLegalToPlay(card)) {
                switch (card.content) {
                    case DRAW2:
                        if (iDW < 0 || card.color == bestColor)
                            iDW = i;
                        break;

                    case SKIP:
                        if (iSK < 0 || card.color == bestColor)
                            iSK = i;
                        break;

                    case REV:
                        if (iRV < 0 || card.color == bestColor)
                            iRV = i;
                        break;

                    case WILD:
                        iWD = i;
                        break;

                    case WILD_DRAW4:
                        iWD4 = i;
                        break;

                    default: // number cards
                        // When you have multiple choices, firstly choose the
                        // cards in your best color, then choose the cards
                        // of the contents that appeared a lot of times.
                        // This can reduce the possibility of changing color
                        // by your opponents. e.g. When you put down the 8th
                        // [nine] card after 7 [nine] cards appeared, no one
                        // can change the color by using another [nine] card.
                        score = -1000000 * (card.color == bestColor ? 1 : 0)
                                - 10000 * uno.getContentAnalysis(card.content)
                                - 100 * uno.getColorAnalysis(card.color)
                                - i;
                        candidates.put(score, card);
                        break;
                }
            }
        }

        // Decision tree
        nextSize = next.getHandSize();
        oppoSize = oppo.getHandSize();
        prevSize = prev.getHandSize();
        if (nextSize == 1) {
            // Strategies when your next player remains only one card.
            // Limit your next player's action as well as you can.
            if (iDW >= 0)
                iBest = iDW;
            else if (lastColor == nextStrong) {
                // Priority when next called Uno & lastColor == nextStrong:
                // 0: Number cards, NOT in color of nextStrong
                // 1: Skip cards, in any color
                // 2: Wild cards, switch to your best color
                // 3: Wild +4 cards, switch to your best color
                // 4: Reverse cards, in any color
                // 5: Draw one, and pray to get one of the above...
                for (int can : candidates.keySet()) {
                    i = -can % 100;
                    if (hand.get(i).color != nextStrong) {
                        iBest = i;
                        break;
                    }
                }
                if (iBest < 0 && iSK >= 0)
                    iBest = iSK;
                if (iBest < 0 && iWD >= 0)
                    iBest = iWD;
                if (iBest < 0 && iWD4 >= 0)
                    iBest = iWD4;
                if (iBest < 0 && iRV >= 0)
                    iBest = iRV;
            } else if (nextStrong != NONE) {
                // Priority when next called Uno & lastColor != nextStrong:
                // (nextStrong is known)
                // 0: Number cards, NOT in color of nextStrong
                // 1: Reverse cards, NOT in color of nextStrong
                // 2: Skip cards, NOT in color of nextStrong
                // 3: Draw one because it's not necessary to use wild cards
                for (int can : candidates.keySet()) {
                    i = -can % 100;
                    if (hand.get(i).color != nextStrong) {
                        iBest = i;
                        break;
                    }
                }
                if (iBest < 0
                        && iRV >= 0
                        && prevSize >= 4
                        && hand.get(iRV).color != nextStrong)
                    iBest = iRV;
                if (iBest < 0 && iSK >= 0 && hand.get(iSK).color != nextStrong)
                    iBest = iSK;
            } else {
                // Priority when next called Uno & nextStrong is unknown:
                // 0: Skip cards, in any color
                // 1: Reverse cards, in any color
                // 2: Wild +4 cards, if no cards matching last color
                // 3: Number cards, in your best color
                // 4: Wild cards, switch to your best color
                // 5: Wild +4 cards, switch to your best color
                // 6: Number cards, in any color
                if (iSK >= 0)
                    iBest = iSK;
                if (iBest < 0 && iRV >= 0)
                    iBest = iRV;
                if (iBest < 0 && iWD4 >= 0 && matches == 0)
                    iBest = iWD4;
                if (iBest < 0 && !candidates.isEmpty()) {
                    for (int can : candidates.keySet()) {
                        i = -can % 100;
                        if (hand.get(i).color == bestColor) {
                            iBest = i;
                            break;
                        }
                    }
                }
                if (iBest < 0 && iWD >= 0)
                    iBest = iWD;
                if (iBest < 0 && iWD4 >= 0)
                    iBest = iWD4;
                if (iBest < 0 && !candidates.isEmpty())
                    iBest = -candidates.firstKey() % 100;
            }
        } else if (prevSize == 1) {
            // Strategies when your previous player remains only one card.
            // Save your action cards as much as you can, because once a reverse
            // card is put down, you can use these cards to limit your previous
            // player's action.
            if (lastColor == prevStrong) {
                // Priority when prev called Uno & lastColor == prevStrong:
                // 0: Skip cards, NOT in color of prevStrong
                // 1: Wild cards, switch to your best color
                // 2: Wild +4 cards, switch to your best color
                // 3: Number cards, in any color, but firstly your best color
                // 4: Draw one because it's not necessary to use other cards
                if (iSK >= 0 && hand.get(iSK).color != prevStrong)
                    iBest = iSK;
                if (iBest < 0 && iWD >= 0)
                    iBest = iWD;
                if (iBest < 0 && iWD4 >= 0)
                    iBest = iWD4;
                if (iBest < 0 && !candidates.isEmpty())
                    iBest = -candidates.firstKey() % 100;
            } else if (prevStrong != NONE) {
                // Priority when prev called Uno & lastColor != prevStrong:
                // (prevStrong is known)
                // 0: Reverse cards, NOT in color of prevStrong
                // 1: Number cards, NOT in color of prevStrong
                // 2: Draw one because it's not necessary to use other cards
                if (iRV >= 0 && hand.get(iRV).color != prevStrong)
                    iBest = iRV;
                if (iBest < 0) {
                    for (int can : candidates.keySet()) {
                        i = -can % 100;
                        if (hand.get(i).color != prevStrong) {
                            iBest = i;
                            break;
                        }
                    }
                }
            } else {
                // Priority when prev called Uno & prevStrong is unknown:
                // 0: Number cards, in your best color
                // 1: Wild cards, switch to your best color
                // 2: Wild +4 cards, switch to your best color
                // 3: Number cards, in any color
                // 4: Draw one. DO NOT PLAY REVERSE CARDS!
                if (!candidates.isEmpty()) {
                    for (int can : candidates.keySet()) {
                        i = -can % 100;
                        if (hand.get(i).color == bestColor) {
                            iBest = i;
                            break;
                        }
                    }
                }
                if (iBest < 0 && iWD >= 0 && lastColor != bestColor)
                    iBest = iWD;
                if (iBest < 0 && iWD4 >= 0 && lastColor != bestColor)
                    iBest = iWD4;
                if (iBest < 0 && !candidates.isEmpty())
                    iBest = -candidates.firstKey() % 100;
            }
        } else if (oppoSize == 1) {
            // Strategies when your opposite player remains only one card.
            // Give more freedom to your next player, the only one that can
            // directly limit your opposite player's action.
            if (lastColor == oppoStrong) {
                // Priority when oppo called Uno & lastColor == oppoStrong:
                // 0: Number cards, NOT in color of oppoStrong
                // 1: Reverse cards, NOT in color of oppoStrong
                // 2: Skip cards, NOT in color of oppoStrong
                // 3: +2 cards, NOT in color of oppoStrong
                // 4: Wild cards, switch to your best color
                // 5: Wild +4 cards, switch to your best color
                // 6: Reverse cards, in color of oppoStrong
                //    (only when prevSize > nextSize)
                //    (pray that prev can limit oppo!)
                // 7: Number cards, in color of oppoStrong
                //    (pray that next can limit oppo!)
                for (int can : candidates.keySet()) {
                    i = -can % 100;
                    if (hand.get(i).color != oppoStrong) {
                        iBest = i;
                        break;
                    }
                }
                if (iBest < 0 && iRV >= 0 && hand.get(iRV).color != oppoStrong)
                    iBest = iRV;
                if (iBest < 0 && iSK >= 0 && hand.get(iSK).color != oppoStrong)
                    iBest = iSK;
                if (iBest < 0 && iDW >= 0 && hand.get(iDW).color != oppoStrong)
                    iBest = iDW;
                if (iBest < 0 && iWD >= 0)
                    iBest = iWD;
                if (iBest < 0 && iWD4 >= 0)
                    iBest = iWD4;
                if (iBest < 0 && iRV >= 0 && prevSize > nextSize)
                    iBest = iRV;
                if (iBest < 0 && !candidates.isEmpty())
                    iBest = -candidates.firstKey() % 100;
            } else if (oppoStrong != NONE) {
                // Priority when oppo called Uno & lastColor != oppoStrong:
                // (oppoStrong is known)
                // 0: Number cards, NOT in color of oppoStrong
                // 1: Reverse cards, NOT in color of oppoStrong
                // 2: Skip cards, NOT in color of oppoStrong
                // 3: +2 cards, NOT in color of oppoStrong
                // 4: Draw one because it's not necessary to use other cards
                for (int can : candidates.keySet()) {
                    i = -can % 100;
                    if (hand.get(i).color != oppoStrong) {
                        iBest = i;
                        break;
                    }
                }
                if (iBest < 0 && iRV >= 0 && hand.get(iRV).color != oppoStrong)
                    iBest = iRV;
                if (iBest < 0 && iSK >= 0 && hand.get(iSK).color != oppoStrong)
                    iBest = iSK;
                if (iBest < 0 && iDW >= 0 && hand.get(iDW).color != oppoStrong)
                    iBest = iDW;
            } else {
                // Priority when oppo called Uno & oppoStrong is unknown:
                // 0: Reverse cards, in any color
                //    (only when prevSize > nextSize)
                // 1: Number cards, in any color, but firstly your best color
                // 2: Wild cards, switch to your best color
                // 3: Wild +4 cards, switch to your best color
                // 4: Draw one because it's not necessary to use other cards
                if (iRV >= 0 && prevSize > nextSize)
                    iBest = iRV;
                if (iBest < 0 && !candidates.isEmpty())
                    iBest = -candidates.firstKey() % 100;
                if (iBest < 0 && iWD >= 0 && lastColor != bestColor)
                    iBest = iWD;
                if (iBest < 0
                        && iWD4 >= 0
                        && nextSize <= 4
                        && lastColor != bestColor)
                    iBest = iWD4;
            }
        } else if (allWild) {
            // Strategies when you remain only wild cards.
            // When your next player remains only a few cards, use [Wild +4]
            // cards at first. Otherwise, use [Wild] cards at first.
            if (nextSize <= 4)
                iBest = iWD4 < 0 ? iWD : iWD4;
            else
                iBest = iWD >= 0 ? iWD : iWD4;
        } else if (lastColor == nextWeak && yourSize > 2) {
            // Strategies when your next player drew a card in their last action.
            // Unless keeping or changing to your best color, you do not need to
            // play your limitation/wild cards. Use them in more dangerous cases.
            // Priority:
            // 0: Reverse cards, in any color
            //    (only when prevSize > nextSize)
            // 1: Number cards, in (nextWeak > bestColor > others)
            // 2: Reverse cards, in any color
            // 3: Skip cards, in your best color
            // 4: +2 cards, in your best color
            if (iRV >= 0 && prevSize > nextSize)
                iBest = iRV;
            if (iBest < 0) {
                for (int can : candidates.keySet()) {
                    i = -can % 100;
                    if (hand.get(i).color == nextWeak) {
                        iBest = i;
                        break;
                    }
                }
            }
            if (iBest < 0 && !candidates.isEmpty())
                iBest = -candidates.firstKey() % 100;
            if (iBest < 0
                    && iRV >= 0
                    && (prevSize >= 4
                    || prev.getRecent() == null))
                iBest = iRV;
            if (iBest < 0
                    && iSK >= 0
                    && oppoSize >= 3
                    && hand.get(iSK).color == bestColor)
                iBest = iSK;
            if (iBest < 0
                    && iDW >= 0
                    && oppoSize >= 3
                    && hand.get(iDW).color == bestColor)
                iBest = iDW;
        } else {
            // Normal strategies
            // Priority:
            // 0: +2 cards, in any color, when nextSize <= 4
            // 1: Skip cards, in any color, when nextSize <= 4
            // 2: Reverse cards, in any color, when prevSize > nextSize,
            //    or prev drew a card in their last action
            // 3: Number cards, in any color, but firstly your best color
            // 4: Skip cards, in your best color
            // 5: +2 cards, in your best color
            // 6: Wild cards, switch to your best color, when nextSize <= 4
            // 7: Wild +4 cards, switch to your best color, when nextSize <= 4
            // 8: Wild +4 cards, when yourSize == 2 && prevSize <= 3 (UNO dash!)
            // 9: Wild cards, when yourSize == 2 && prevSize <= 3 (UNO dash!)
            if (iDW + iSK > -2 && nextSize <= 4 && nextSize - oppoSize <= 1)
                iBest = Math.max(iDW, iSK);
            if (iBest < 0
                    && iRV >= 0
                    && (prevSize > nextSize
                    || prev.getRecent() == null))
                iBest = iRV;
            if (iBest < 0 && !candidates.isEmpty())
                iBest = -candidates.firstKey() % 100;
            if (iBest < 0 && iRV >= 0 && prevSize >= 4)
                iBest = iRV;
            if (iBest < 0
                    && iSK >= 0
                    && oppoSize >= 3
                    && hand.get(iSK).color == bestColor)
                iBest = iSK;
            if (iBest < 0
                    && iDW >= 0
                    && oppoSize >= 3
                    && hand.get(iDW).color == bestColor)
                iBest = iDW;
            if (iBest < 0 && iWD >= 0 && nextSize <= 4)
                iBest = iWD;
            if (iBest < 0 && iWD4 >= 0 && nextSize <= 4)
                iBest = iWD4;
            if (iBest < 0 && iWD4 >= 0 && yourSize == 2 && prevSize <= 3)
                iBest = iWD4;
            if (iBest < 0 && iWD >= 0 && yourSize == 2 && prevSize <= 3)
                iBest = iWD;
            if (iBest < 0 && yourSize == Uno.MAX_HOLD_CARDS) {
                // When you are holding 26 cards, which means you cannot hold
                // more cards, you need to play your action/wild cards to keep
                // game running, even if it's not worth enough to use them.
                if (iSK >= 0)
                    iBest = iSK;
                else if (iDW >= 0)
                    iBest = iDW;
                else if (iRV >= 0)
                    iBest = iRV;
                else if (iWD >= 0)
                    iBest = iWD;
                else if (iWD4 >= 0)
                    iBest = iWD4;
            }
        }

        return iBest < 0
                ? new Pair<>(iBest, lastColor)
                : hand.get(iBest).isWild()
                ? new Pair<>(iBest, bestColor)
                : new Pair<>(iBest, hand.get(iBest).color);
    }

    /**
     * AI Strategies in 2vs2 special rule. Analyze current player's hand cards,
     * and calculate which is the best card to play out.
     *
     * @return A pair of value. The first value tells the index of the best
     * card to play (-1 if no appropriate card), the second value tells the
     * following legal color.
     */
    public static Pair<Integer, Color> teamAI_bestCardIndex4NowPlayer() {
        Card card;
        Uno uno = Uno.instance;
        int yourSize, nextSize;
        int oppoSize, prevSize;
        Color bestColor, lastColor;
        int i, iBest, matches, score;
        int iRV, iSK, iDW, iWD, iWD4;
        Player next = uno.getNextPlayer();
        Player oppo = uno.getOppoPlayer();
        Player prev = uno.getPrevPlayer();
        var hand = uno.getHandOf(uno.getNow());
        Color nextStrong = next.getStrongColor();
        Color oppoStrong = oppo.getStrongColor();
        Color prevStrong = prev.getStrongColor();

        yourSize = hand.size();
        if (yourSize == 1) {
            // Only one card remained. Play it when it's legal.
            return uno.isLegalToPlay(hand.get(0))
                    ? new Pair<>(0, hand.get(0).color)
                    : new Pair<>(-1, uno.lastColor());
        }

        candidates.clear();
        lastColor = uno.lastColor();
        bestColor = calcBestColor4NowPlayer();
        iBest = iRV = iSK = iDW = iWD = iWD4 = -1;
        for (i = matches = 0; i < yourSize; ++i) {
            // Index of any kind
            card = hand.get(i);
            if (card.color == lastColor) {
                ++matches;
            }

            if (uno.isLegalToPlay(card)) {
                switch (card.content) {
                    case DRAW2:
                        if (iDW < 0 || card.color == bestColor)
                            iDW = i;
                        break;

                    case SKIP:
                        if (iSK < 0 || card.color == bestColor)
                            iSK = i;
                        break;

                    case REV:
                        if (iRV < 0 || card.color == bestColor)
                            iRV = i;
                        break;

                    case WILD:
                        iWD = i;
                        break;

                    case WILD_DRAW4:
                        iWD4 = i;
                        break;

                    default: // number cards
                        // When you have multiple choices, firstly choose the
                        // cards in your best color, then choose the cards
                        // of the contents that appeared a lot of times.
                        // This can reduce the possibility of changing color
                        // by your opponents. e.g. When you put down the 8th
                        // [nine] card after 7 [nine] cards appeared, no one
                        // can change the color by using another [nine] card.
                        score = -1000000 * (card.color == bestColor ? 1 : 0)
                                - 10000 * uno.getContentAnalysis(card.content)
                                - 100 * uno.getColorAnalysis(card.color)
                                - i;
                        candidates.put(score, card);
                        break;
                }
            }
        }

        // Decision tree
        nextSize = next.getHandSize();
        oppoSize = oppo.getHandSize();
        prevSize = prev.getHandSize();
        if (nextSize == 1) {
            // Strategies when your next player remains only one card.
            // Limit your next player's action as well as you can.
            if (iDW >= 0)
                iBest = iDW;
            if (iBest < 0 && iSK >= 0)
                iBest = iSK;
            if (iBest < 0 && iRV >= 0)
                iBest = iRV;
            if (iBest < 0 && iWD4 >= 0 && matches == 0)
                iBest = iWD4;
            if (iBest < 0 && iWD >= 0 && lastColor != bestColor)
                iBest = iWD;
            if (iBest < 0 && iWD4 >= 0 && lastColor != bestColor)
                iBest = iWD4;
            if (iBest < 0) {
                for (int can : candidates.keySet()) {
                    i = -can % 100;
                    if (hand.get(i).color != nextStrong) {
                        iBest = i;
                        break;
                    }
                }
            }
            if (iBest < 0 && iWD >= 0)
                iBest = iWD;
        } else if (prevSize == 1) {
            // Strategies when your previous player remains only one card.
            for (int can : candidates.keySet()) {
                i = -can % 100;
                if (hand.get(i).color != prevStrong) {
                    iBest = i;
                    break;
                }
            }
            if (iBest < 0 && iSK >= 0 && hand.get(iSK).color != prevStrong)
                iBest = iSK;
            if (iBest < 0 && iDW >= 0 && hand.get(iDW).color != prevStrong)
                iBest = iDW;
            if (iBest < 0 && iWD >= 0 && lastColor != bestColor)
                iBest = iWD;
            if (iBest < 0 && iWD4 >= 0 && lastColor != bestColor)
                iBest = iWD4;
            if (iBest < 0 && !candidates.isEmpty())
                iBest = -candidates.firstKey() % 100;
        } else if (oppoSize == 1) {
            // Strategies when your teammate remains only one card.
            if (iSK >= 0)
                iBest = iSK;
            if (iBest < 0 && iDW >= 0)
                iBest = iDW;
            if (iBest < 0 && iWD4 >= 0 && matches == 0)
                iBest = iWD4;
            if (iBest < 0 && iRV >= 0 && hand.get(iRV).color == oppoStrong)
                iBest = iRV;
            if (iBest < 0) {
                for (int can : candidates.keySet()) {
                    i = -can % 100;
                    if (hand.get(i).color != oppoStrong) {
                        iBest = i;
                        break;
                    }
                }
            }
            if (iBest < 0 && iWD >= 0 && lastColor != oppoStrong)
                iBest = iWD;
            if (iBest < 0 && iRV >= 0 && prevSize < nextSize)
                iBest = iRV;
            if (iBest < 0 && !candidates.isEmpty())
                iBest = -candidates.firstKey() % 100;
            if (iBest < 0 && iRV >= 0)
                iBest = iRV;
            if (iBest < 0 && iWD >= 0)
                iBest = iWD;
            if (iBest < 0 && iWD4 >= 0)
                iBest = iWD4;
        } else {
            // Normal strategies
            if (iSK >= 0 && hand.get(iSK).color == oppoStrong)
                iBest = iSK;
            if (iBest < 0
                    && iRV >= 0
                    && (hand.get(iRV).color == oppoStrong
                    || prev.getRecent() == null))
                iBest = iRV;
            if (iBest < 0 && !candidates.isEmpty())
                iBest = -candidates.firstKey() % 100;
            if (iBest < 0 && iSK >= 0)
                iBest = iSK;
            if (iBest < 0 && iDW >= 0)
                iBest = iDW;
            if (iBest < 0 && iRV >= 0)
                iBest = iRV;
            if (iBest < 0 && iWD >= 0 && lastColor != oppoStrong)
                iBest = iWD;
            if (iBest < 0 && iWD4 >= 0 && lastColor != oppoStrong)
                iBest = iWD4;
        }

        return iBest < 0
                ? new Pair<>(iBest, lastColor)
                : hand.get(iBest).isWild()
                ? new Pair<>(iBest, bestColor)
                : new Pair<>(iBest, hand.get(iBest).color);
    }

    /**
     * AI Strategies in 7-0 special rule. Analyze current player's hand cards,
     * and calculate which is the best card to play out.
     *
     * @return A pair of value. The first value tells the index of the best
     * card to play (-1 if no appropriate card), the second value tells the
     * following legal color.
     */
    public static Pair<Integer, Color> sevenZeroAI_bestCardIndex4NowPlayer() {
        Card card;
        Uno uno = Uno.instance;
        int yourSize, nextSize;
        int oppoSize, prevSize;
        Color bestColor, lastColor;
        int i, i0, iBest, matches, score;
        int i7, iRV, iSK, iDW, iWD, iWD4;
        Player next = uno.getNextPlayer();
        Player oppo = uno.getOppoPlayer();
        Player prev = uno.getPrevPlayer();
        var hand = uno.getHandOf(uno.getNow());
        Color nextStrong = next.getStrongColor();
        Color oppoStrong = oppo.getStrongColor();
        Color prevStrong = prev.getStrongColor();

        yourSize = hand.size();
        if (yourSize == 1) {
            // Only one card remained. Play it when it's legal.
            return uno.isLegalToPlay(hand.get(0))
                    ? new Pair<>(0, hand.get(0).color)
                    : new Pair<>(-1, uno.lastColor());
        }

        candidates.clear();
        lastColor = uno.lastColor();
        bestColor = calcBestColor4NowPlayer();
        iBest = i0 = i7 = iRV = iSK = iDW = iWD = iWD4 = -1;
        for (i = matches = 0; i < yourSize; ++i) {
            // Index of any kind
            card = hand.get(i);
            if (card.color == lastColor) {
                ++matches;
            }

            if (uno.isLegalToPlay(card)) {
                switch (card.content) {
                    case DRAW2:
                        if (iDW < 0 || card.color == bestColor)
                            iDW = i;
                        break;

                    case SKIP:
                        if (iSK < 0 || card.color == bestColor)
                            iSK = i;
                        break;

                    case REV:
                        if (iRV < 0 || card.color == bestColor)
                            iRV = i;
                        break;

                    case WILD:
                        iWD = i;
                        break;

                    case WILD_DRAW4:
                        iWD4 = i;
                        break;

                    case NUM7:
                        if (i7 < 0 || card.color == bestColor)
                            i7 = i;
                        break;

                    case NUM0:
                        if (i0 < 0 || card.color == bestColor)
                            i0 = i;
                        break;

                    default: // number cards
                        // When you have multiple choices, firstly choose the
                        // cards in your best color, then choose the cards
                        // of the contents that appeared a lot of times.
                        // This can reduce the possibility of changing color
                        // by your opponents. e.g. When you put down the 8th
                        // [nine] card after 7 [nine] cards appeared, no one
                        // can change the color by using another [nine] card.
                        score = -1000000 * (card.color == bestColor ? 1 : 0)
                                - 10000 * uno.getContentAnalysis(card.content)
                                - 100 * uno.getColorAnalysis(card.color)
                                - i;
                        candidates.put(score, card);
                        break;
                }
            }
        }

        // Decision tree
        nextSize = next.getHandSize();
        oppoSize = oppo.getHandSize();
        prevSize = prev.getHandSize();
        if (nextSize == 1) {
            // Strategies when your next player remains only one card.
            // Firstly consider to use a 7 to steal the UNO, if can't,
            // limit your next player's action as well as you can.
            if (i7 >= 0
                    && (yourSize > 2
                    || (hand.get(1 - i7).content != NUM7
                    && hand.get(1 - i7).content != WILD
                    && hand.get(1 - i7).content != WILD_DRAW4
                    && hand.get(1 - i7).color != hand.get(i7).color)))
                iBest = i7;
            if (iBest < 0
                    && i0 >= 0
                    && (yourSize > 2
                    || (hand.get(1 - i0).content != NUM0
                    && hand.get(1 - i0).content != WILD
                    && hand.get(1 - i0).content != WILD_DRAW4
                    && hand.get(1 - i0).color != hand.get(i0).color)))
                iBest = i0;
            if (iBest < 0 && iDW >= 0)
                iBest = iDW;
            if (iBest < 0 && iSK >= 0)
                iBest = iSK;
            if (iBest < 0 && iRV >= 0)
                iBest = iRV;
            if (iBest < 0 && iWD4 >= 0 && matches == 0)
                iBest = iWD4;
            if (iBest < 0 && iWD >= 0 && lastColor != bestColor)
                iBest = iWD;
            if (iBest < 0 && iWD4 >= 0 && lastColor != bestColor)
                iBest = iWD4;
            if (iBest < 0) {
                for (int can : candidates.keySet()) {
                    i = -can % 100;
                    if (hand.get(i).color != nextStrong) {
                        iBest = i;
                        break;
                    }
                }
            }
            if (iBest < 0 && iWD >= 0 && i7 + i0 > -2)
                iBest = iWD;
        } else if (prevSize == 1) {
            // Strategies when your previous player remains only one card.
            // Consider to use a 0 or 7 to steal the UNO.
            if (i0 >= 0)
                iBest = i0;
            if (iBest < 0 && i7 >= 0)
                iBest = i7;
            if (iBest < 0) {
                for (int can : candidates.keySet()) {
                    i = -can % 100;
                    if (hand.get(i).color != prevStrong) {
                        iBest = i;
                        break;
                    }
                }
            }
            if (iBest < 0 && iSK >= 0 && hand.get(iSK).color != prevStrong)
                iBest = iSK;
            if (iBest < 0 && iDW >= 0 && hand.get(iDW).color != prevStrong)
                iBest = iDW;
            if (iBest < 0 && iWD >= 0 && lastColor != bestColor)
                iBest = iWD;
            if (iBest < 0 && iWD4 >= 0 && lastColor != bestColor)
                iBest = iWD4;
            if (iBest < 0 && !candidates.isEmpty())
                iBest = -candidates.firstKey() % 100;
        } else if (oppoSize == 1) {
            // Strategies when your opposite player remains only one card.
            // Consider to use a 7 to steal the UNO.
            if (i7 >= 0)
                iBest = i7;
            if (iBest < 0 && i0 >= 0)
                iBest = i0;
            if (iBest < 0) {
                for (int can : candidates.keySet()) {
                    i = -can % 100;
                    if (hand.get(i).color != oppoStrong) {
                        iBest = i;
                        break;
                    }
                }
            }
            if (iBest < 0 && iRV >= 0 && prevSize > nextSize)
                iBest = iRV;
            if (iBest < 0 && iSK >= 0 && hand.get(iSK).color != oppoStrong)
                iBest = iSK;
            if (iBest < 0 && iDW >= 0 && hand.get(iDW).color != oppoStrong)
                iBest = iDW;
            if (iBest < 0 && iWD >= 0 && lastColor != bestColor)
                iBest = iWD;
            if (iBest < 0 && iWD4 >= 0 && lastColor != bestColor)
                iBest = iWD4;
            if (iBest < 0 && !candidates.isEmpty())
                iBest = -candidates.firstKey() % 100;
        } else {
            // Normal strategies
            if (i0 >= 0 && hand.get(i0).color == prevStrong)
                iBest = i0;
            if (iBest < 0
                    && i7 >= 0
                    && (hand.get(i7).color == prevStrong
                    || hand.get(i7).color == oppoStrong
                    || hand.get(i7).color == nextStrong))
                iBest = i7;
            if (iBest < 0
                    && iRV >= 0
                    && (prevSize > nextSize
                    || prev.getRecent() == null))
                iBest = iRV;
            if (iBest < 0 && !candidates.isEmpty())
                iBest = -candidates.firstKey() % 100;
            if (iBest < 0 && iSK >= 0)
                iBest = iSK;
            if (iBest < 0 && iDW >= 0)
                iBest = iDW;
            if (iBest < 0 && iRV >= 0)
                iBest = iRV;
            if (iBest < 0 && iWD >= 0)
                iBest = iWD;
            if (iBest < 0 && iWD4 >= 0)
                iBest = iWD4;
            if (iBest < 0
                    && i0 >= 0
                    && (yourSize > 2
                    || (hand.get(1 - i0).content != NUM0
                    && hand.get(1 - i0).content != WILD
                    && hand.get(1 - i0).content != WILD_DRAW4
                    && hand.get(1 - i0).color != hand.get(i0).color)))
                iBest = i0;
            if (iBest < 0 && i7 >= 0)
                iBest = i7;
        }

        return iBest < 0
                ? new Pair<>(iBest, lastColor)
                : hand.get(iBest).isWild()
                ? new Pair<>(iBest, bestColor)
                : new Pair<>(iBest, hand.get(iBest).color);
    }
}

// E.O.F
