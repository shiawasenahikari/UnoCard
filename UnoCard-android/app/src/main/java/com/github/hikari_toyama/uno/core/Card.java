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

import androidx.annotation.NonNull;

import org.opencv.core.Mat;

/**
 * Uno Card Class.
 */
public class Card implements Comparable<Card> {
    /**
     * Generate card name via given color and content.
     */
    static final String[] NAME = {
            "[R]0", "[R]1", "[R]2", "[R]3", "[R]4", "[R]5", "[R]6",
            "[R]7", "[R]8", "[R]9", "[R]+2", "[R]Reverse", "[R]Skip",
            "[B]0", "[B]1", "[B]2", "[B]3", "[B]4", "[B]5", "[B]6",
            "[B]7", "[B]8", "[B]9", "[B]+2", "[B]Reverse", "[B]Skip",
            "[G]0", "[G]1", "[G]2", "[G]3", "[G]4", "[G]5", "[G]6",
            "[G]7", "[G]8", "[G]9", "[G]+2", "[G]Reverse", "[G]Skip",
            "[Y]0", "[Y]1", "[Y]2", "[Y]3", "[Y]4", "[Y]5", "[Y]6",
            "[Y]7", "[Y]8", "[Y]9", "[Y]+2", "[Y]Reverse", "[Y]Skip",
            "Wild", "Wild +4"
    };

    /**
     * Card's ID, has the value of 39 + content (for a wild card)
     * or 13 * (color - 1) + content (for a non-wild card)
     */
    public final int id;

    /**
     * Card's name, e.g. "[B]3"
     */
    public final String name;

    /**
     * Card's color, e.g. Color::BLUE
     */
    public final Color color;

    /**
     * Card's image resource, e.g. QImage("resource/front_b3.png")
     */
    public final Mat image;

    /**
     * Card's dark image resource, e.g. QImage("resource/dark_b3.png")
     */
    public final Mat darkImg;

    /**
     * Card's content, e.g. Content::NUM3
     */
    public final Content content;

    /**
     * Constructor. Provide parameters for a Uno card and create its instance.
     */
    public Card(Mat image, Mat darkImg, Color color, Content content) {
        this.id = color == NONE
                ? 39 + content.ordinal()
                : 13 * (color.ordinal() - 1) + content.ordinal();
        this.name = NAME[id];
        this.color = color;
        this.image = image;
        this.darkImg = darkImg;
        this.content = content;
    }

    /**
     * Compare two Card instances in lexicographical order.
     *
     * @param that Compare to which Card.
     * @return A negative number if this < that, zero if this == that,
     * or a positive number if this > that.
     */
    @Override
    public int compareTo(Card that) {
        return this.id - that.id;
    }

    /**
     * Compare two Card instances in lexicographical order.
     *
     * @param that Compare to which Card.
     * @return True if this == that, or false if not.
     */
    @Override
    public boolean equals(Object that) {
        return this == that
                || (that instanceof Card
                && this.id == ((Card) that).id);
    }

    /**
     * @return This card's id.
     */
    @Override
    public int hashCode() {
        return this.id;
    }

    /**
     * @return True if this card is a [Wild] or [Wild +4].
     */
    public boolean isWild() {
        return color == NONE;
    }

    /**
     * @return This card's name.
     */
    @NonNull
    @Override
    public String toString() {
        return name;
    }
}

// E.O.F
