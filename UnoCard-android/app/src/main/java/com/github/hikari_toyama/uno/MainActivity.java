//==============================================================================
//
// Uno Card Game 4 Droid
// Author: Hikari Toyama
// Compile Environment: Android Studio Rabbit 3
// COPYRIGHT HIKARI TOYAMA, 1992-2027. ALL RIGHTS RESERVED.
//
//==============================================================================

package com.github.hikari_toyama.uno;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Pair;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.DialogFragment;

import com.github.hikari_toyama.uno.core.AI;
import com.github.hikari_toyama.uno.core.Card;
import com.github.hikari_toyama.uno.core.Color;
import com.github.hikari_toyama.uno.core.Content;
import com.github.hikari_toyama.uno.core.I18N;
import com.github.hikari_toyama.uno.core.Player;
import com.github.hikari_toyama.uno.core.Uno;

import org.opencv.android.OpenCVLoader;
import org.opencv.android.Utils;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Point;
import org.opencv.core.Scalar;
import org.opencv.core.Size;
import org.opencv.imgproc.FontFace;
import org.opencv.imgproc.Imgproc;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

/**
 * AnimateLayer Class.
 */
class AnimateLayer {
    Mat elem;
    int x1, y1, x2, y2;
}

/**
 * Game UI.
 */
@SuppressWarnings("ClickableViewAccessibility")
public class MainActivity extends AppCompatActivity
        implements Handler.Callback, Runnable, View.OnTouchListener {
    static final boolean OPENCV_INIT_SUCCESS = OpenCVLoader.initLocal();
    static final Scalar RGB_YELLOW = new Scalar(0xFF, 0xAA, 0x11, 0xFF);
    static final Scalar PEN_YELLOW = new Scalar(0xFF, 0xCC, 0x11, 0xFF);
    static final Scalar PEN_WHITE = new Scalar(0xCC, 0xCC, 0xCC, 0xFF);
    static final Scalar RGB_GREEN = new Scalar(0x55, 0xAA, 0x55, 0xFF);
    static final Scalar PEN_GREEN = new Scalar(0x77, 0xCC, 0x77, 0xFF);
    static final Scalar RGB_BLUE = new Scalar(0x55, 0x55, 0xFF, 0xFF);
    static final Scalar PEN_BLUE = new Scalar(0x77, 0x77, 0xFF, 0xFF);
    static final Scalar RGB_RED = new Scalar(0xFF, 0x55, 0x55, 0xFF);
    static final Scalar PEN_RED = new Scalar(0xFF, 0x77, 0x77, 0xFF);
    static final int STAT_ASK_KEEP_PLAY = 0x8888;
    static final int STAT_SEVEN_TARGET = 0x7777;
    static final int STAT_DOUBT_WILD4 = 0x6666;
    static final int STAT_WILD_COLOR = 0x5555;
    static final int STAT_GAME_OVER = 0x4444;
    static final int STAT_NEW_GAME = 0x3333;
    static final int STAT_WELCOME = 0x2222;
    static final int STAT_IDLE = 0x1111;
    MediaPlayer mMediaPlay;
    AnimateLayer[] mLayer;
    SoundPool mSoundPool;
    ImageView mImgScreen;
    Handler mMainHandler;
    Handler mSubHandler;
    boolean mInSettings;
    int mIdxChoice;
    FontFace mFont;
    Mat[] mBackup;
    int mHideFlag;
    float mSndVol;
    float mBgmVol;
    boolean mAuto;
    Bitmap mBmp;
    int mWinner;
    int mStatus;
    int sndPlay;
    int sndDraw;
    int sndLose;
    int sndWin;
    int sndUno;
    int mSpeed;
    int mScore;
    int mDiff;
    I18N i18n;
    Mat mScr;
    Uno mUno;

    /**
     * Triggered when application starts.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences sp;
        AudioAttributes attr;
        DialogFragment dialog;

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mMainHandler = new Handler(Looper.getMainLooper(), this);
        if (OPENCV_INIT_SUCCESS) {
            if (Locale.getDefault().toString().contains("zh")) {
                i18n = I18N.ZH_CN;
            } else if (Locale.getDefault().toString().contains("ja")) {
                i18n = I18N.JA_JP;
            } else {
                i18n = I18N.EN_US;
            }

            sp = getSharedPreferences("UnoStat", Context.MODE_PRIVATE);
            mScore = sp.getInt("score", 0);
            mUno = Uno.getInstance(this);
            mUno.setLevel(sp.getInt("level", Uno.LEVEL_EASY));
            mUno.setGameMode(sp.getInt("gameMode", Uno.MODE_NORMAL));
            mUno.setStackRule(sp.getInt("stackRule", 0));
            mUno.setInitialCards(sp.getInt("initialCards", 7));
            mUno.setForcePlayRule(sp.getInt("forcePlayRule", 0));
            mSpeed = Math.clamp(sp.getInt("speed", 1), 1, 3);
            attr = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build();
            mSoundPool = new SoundPool.Builder()
                    .setMaxStreams(2)
                    .setAudioAttributes(attr)
                    .build();
            sndUno = mSoundPool.load(this, R.raw.snd_uno, 1);
            sndWin = mSoundPool.load(this, R.raw.snd_win, 1);
            sndLose = mSoundPool.load(this, R.raw.snd_lose, 1);
            sndDraw = mSoundPool.load(this, R.raw.snd_draw, 1);
            sndPlay = mSoundPool.load(this, R.raw.snd_play, 1);
            mMediaPlay = MediaPlayer.create(this, R.raw.bgm);
            mBgmVol = sp.getFloat("bgmVol", 0.5f);
            mMediaPlay.setVolume(mBgmVol, mBgmVol);
            mMediaPlay.setLooping(true);
            mAuto = false;
            mIdxChoice = -1;
            mHideFlag = 0x00;
            mInSettings = false;
            mWinner = Player.YOU;
            mFont = new FontFace(loadFont());
            mScr = Mat.zeros(900, 1600, CvType.CV_8UC4);
            mLayer = new AnimateLayer[4];
            mBackup = new Mat[4];
            for (int i = 0; i < 4; ++i) {
                mLayer[i] = new AnimateLayer();
                mBackup[i] = Mat.zeros(900, 1600, CvType.CV_8UC4);
            }
            mBmp = Bitmap.createBitmap(1600, 900, Bitmap.Config.ARGB_8888);
            mImgScreen = findViewById(R.id.imgMainScreen);
            new Thread(this).start();
            mImgScreen.setOnTouchListener(this);
        } else {
            dialog = new UnsupportedDeviceDialog();
            dialog.show(getSupportFragmentManager(), "UnsupportedDeviceDialog");
        }
    }

    /**
     * Load our custom font.
     *
     * @return Absolute path to our custom font.
     */
    String loadFont() {
        int len;
        File file;
        byte[] buf;
        InputStream in;
        OutputStream out;

        file = new File(getFilesDir(), "noto.ttc");
        if (!file.exists()) {
            try {
                in = getAssets().open("noto.ttc");
                out = new FileOutputStream(file);
                buf = new byte[8192];
                for (len = in.read(buf); len != -1; len = in.read(buf)) {
                    out.write(buf, 0, len);
                }

                out.flush();
                out.close();
                in.close();
            } catch (IOException e) {
                // Won't happen, since resources are bounded in our application.
                throw new AssertionError(e);
            }
        }

        return file.getAbsolutePath();
    }

    /**
     * Triggered when activity gets focus.
     */
    @Override
    protected void onResume() {
        SharedPreferences sp;

        super.onResume();
        if (OPENCV_INIT_SUCCESS) {
            sp = getSharedPreferences("UnoStat", Context.MODE_PRIVATE);
            mSndVol = sp.getFloat("sndVol", 0.5f);
            mMediaPlay.start();
        }
    }

    /**
     * Entry of our thread. Do consuming operations here.
     */
    @Override
    public void run() {
        Looper.prepare();
        // noinspection DataFlowIssue
        mSubHandler = new Handler(Looper.myLooper(), this::handleMessage2);
        setStatus(STAT_WELCOME);
        Looper.loop();
    }

    /**
     * Let our UI wait the number of specified milliseconds.
     *
     * @param millis How many milliseconds to wait.
     */
    void threadWait(long millis) {
        long end = System.currentTimeMillis() + millis / mSpeed;

        while (System.currentTimeMillis() < end) {
            mSubHandler.removeCallbacksAndMessages(null);
        }
    }

    /**
     * Change the value of global variable [mStatus]
     * and do the following operations when necessary.
     *
     * @param status New status value.
     */
    void setStatus(int status) {
        do switch (mStatus = status) {
            case STAT_WELCOME:
                if (mInSettings) {
                    refreshScreen(i18n.info_ruleSettings());
                } else {
                    refreshScreen(i18n.info_welcome());
                }
                break;

            case STAT_NEW_GAME:
                mStatus = STAT_IDLE;

                // If quit during game, lose 200 points
                mScore -= 200;
                mUno.start();
                mIdxChoice = -1;
                refreshScreen(i18n.info_ready());
                threadWait(2000);
                switch (mUno.getRecentInfo()[3].card.content) {
                    case DRAW2:
                        // If starting with a [+2], let dealer draw 2 cards.
                        status = draw(2, /* force */ true);
                        break;

                    case SKIP:
                        // If starting with a [skip], skip dealer's turn.
                        refreshScreen(i18n.info_skipped(mUno.getNow()), 0x00);
                        threadWait(1500);
                        status = mUno.switchNow();
                        break;

                    case REV:
                        // If starting with a [reverse], change the action
                        // sequence to COUNTERCLOCKWISE.
                        mUno.switchDirection();
                        refreshScreen(i18n.info_dirChanged());
                        threadWait(1500);
                        status = mUno.getNow();
                        break;

                    default:
                        // Otherwise, go to dealer's turn.
                        status = mUno.getNow();
                        break;
                }
                break;

            case Player.COM1:
            case Player.COM2:
            case Player.COM3:
                // AI player's turn
                status = requestAI();
                break;

            case Player.YOU:
                // Your turn, select a hand card to play, or draw a card
                if (mInSettings) {
                    refreshScreen("");
                } else if (mAuto
                        || mUno.legalCardsCount4NowPlayer() == 0
                        || mUno.getHandOf(Player.YOU).size() == 1) {
                    status = requestAI();
                } else if (mIdxChoice < 0) {
                    int r = mUno.getStackRule();
                    int c = mUno.getStackCount();

                    refreshScreen(c == 0
                            ? i18n.info_yourTurn()
                            : i18n.info_yourTurn_stack(c, r));
                } else {
                    var hand = mUno.getHandOf(Player.YOU);
                    Card card = hand.get(mIdxChoice);

                    refreshScreen(mUno.isLegalToPlay(card)
                            ? i18n.info_clickAgainToPlay(card.name)
                            : i18n.info_cannotPlay(card.name));
                }
                break;

            case STAT_WILD_COLOR:
                // Need to specify the following legal color after played a
                // wild card. Draw color sectors in the center of screen
                refreshScreen(i18n.ask_color(), 0x21);
                break;

            case STAT_DOUBT_WILD4:
                if (mUno.getNext() == Player.YOU && !mAuto) {
                    // Challenge or not is decided by you
                    int now = mUno.getNow();
                    int color = mUno.next2lastColor().ordinal();

                    refreshScreen(i18n.ask_challenge(now, color), 0x00);
                } else if (AI.needToChallenge()) {
                    // Challenge or not is decided by AI
                    status = onChallenge();
                } else {
                    mUno.switchNow();
                    status = draw(4, /* force */ true);
                }
                break;

            case STAT_SEVEN_TARGET:
                // In 7-0 rule, when someone put down a seven card, the player
                // must swap hand cards with another player immediately.
                if (mAuto || mUno.getNow() != Player.YOU) {
                    // Seven-card is played by AI. Select target automatically.
                    status = swapWith(AI.calcBestSwapTarget4NowPlayer());
                } else {
                    // Seven-card is played by you. Select target manually.
                    refreshScreen(i18n.ask_target(), 0x00);
                }
                break;

            case STAT_ASK_KEEP_PLAY:
                // A legal card is drawn in your turn, ask to play it or not
                if (mAuto) {
                    status = play(mIdxChoice, AI.calcBestColor4NowPlayer());
                } else {
                    refreshScreen(i18n.ask_keep_play(), 0x01);
                }
                break;

            case STAT_GAME_OVER:
                if (mInSettings) {
                    refreshScreen(i18n.info_ruleSettings());
                } else {
                    refreshScreen(i18n.info_gameOver(mScore, mDiff));
                }
                break;

            default:
                break;
        } while (mStatus != status);
    }

    /**
     * Measure the text width, using our custom font.
     * <p>
     * SPECIAL: In the text string, you can use color marks ([R], [B],
     * [G], [W] and [Y]) to control the color of the remaining text.
     * COLOR MARKS SHOULD NOT BE TREATED AS PRINTABLE CHARACTERS.
     *
     * @param text Measure which text's width.
     * @return Width of the provided text (unit: pixels).
     */
    int measureTextWidth(String text) {
        int width = 0;
        char[] txt = text.toCharArray();

        for (int i = 0, n = txt.length; i < n; ++i) {
            if ('[' == txt[i] && i + 2 < n && txt[i + 2] == ']') {
                i += 2;
            } else {
                width += ' ' <= txt[i] && txt[i] <= '~' ? 17 : 33;
            }
        }

        return width;
    }

    /**
     * Put text on image, using our custom font.
     * <p>
     * SPECIAL: In the text string, you can use color marks ([R], [B],
     * [G], [W] and [Y]) to control the color of the remaining text.
     *
     * @param text Put which text.
     * @param x    Put on where (x coordinate).
     * @param y    Put on where (y coordinate).
     */
    void putText(String text, int x, int y) {
        Scalar pen = PEN_WHITE;
        Point pt = new Point(x, y);
        char[] txt = text.toCharArray();

        for (int i = 0, n = txt.length; i < n; ++i) {
            if ('[' == txt[i] && i + 2 < n && txt[i + 2] == ']') {
                ++i;
                if (txt[i] == 'R')
                    pen = PEN_RED;
                if (txt[i] == 'B')
                    pen = PEN_BLUE;
                if (txt[i] == 'G')
                    pen = PEN_GREEN;
                if (txt[i] == 'W')
                    pen = PEN_WHITE;
                if (txt[i] == 'Y')
                    pen = PEN_YELLOW;
                ++i;
            } else {
                Imgproc.putText(mScr, text.substring(i, i + 1), pt, pen, mFont, 34);
                pt.x = (x += ' ' <= txt[i] && txt[i] <= '~' ? 17 : 33);
            }
        }
    }

    /**
     * Shortcut of refreshScreen(message, 0xff).
     */
    void refreshScreen(String message) {
        refreshScreen(message, 0xff);
    }

    /**
     * Refresh the screen display. The content of global variable [sScreen]
     * will be changed after calling this function.
     *
     * @param message Extra message to show.
     * @param area    Refresh which area. Use | to select multiple areas.
     *                0x01 = Your hand card area
     *                0x02 = WEST's hand card area
     *                0x04 = NORTH's hand card area
     *                0x08 = EAST's hand card area
     *                0x10 = (Reversed bit, not used yet)
     *                0x20 = Left-bottom & Right-bottom corner
     *                0x40 = Center deck area
     *                0x80 = Recent card area
     *                0xff = Full screen (default)
     */
    void refreshScreen(String message, int area) {
        Mat image;
        Size axes;
        String info;
        Point center;
        boolean active;
        Uno.RecentInfo[] recent;
        int i, x, y, remain, size, status, used, width;

        // Lock the value of global variable [mStatus]
        status = mStatus;

        // Clear
        if ((area &= 0xff) == 0xff) {
            mUno.getBackground().copyTo(mScr);
        } else {
            image = mUno.getBackground().submat(584, 632, 200, 1400);
            image.copyTo(mScr.submat(584, 632, 200, 1400));
        }

        // Message area
        width = measureTextWidth(message);
        putText(message, 800 - width / 2, 620);

        // Left-bottom & Right-bottom corner
        if ((area & 0x20) != 0x00) {
            if (area != 0xff) {
                image = mUno.getBackground().submat(844, 892, 20, 190);
                image.copyTo(mScr.submat(844, 892, 20, 190));
                image = mUno.getBackground().submat(844, 892, 1427, 1580);
                image.copyTo(mScr.submat(844, 892, 1427, 1580));
            }

            // Left-bottom corner: <SETTINGS> button
            // Shows only when game is not in process
            if (status == Player.YOU
                    || status == STAT_WELCOME
                    || status == STAT_GAME_OVER) {
                active = mInSettings;
                putText(i18n.btn_settings(active), 20, 880);
            }

            // Right-bottom corner: <AUTO>
            if (!mInSettings && status == Player.YOU && !mAuto) {
                width = measureTextWidth(i18n.btn_auto());
                putText(i18n.btn_auto(), 1580 - width, 880);
            }
        }

        if (mInSettings) {
            // Show special screen when configuring game settings
            // BGM switch
            info = i18n.label_bgm();
            width = measureTextWidth(info);
            putText(info, 268 - width / 2, 60);
            image = mBgmVol > 0.0f
                    ? mUno.findCard(Color.GREEN, Content.REV).image
                    : mUno.findCard(Color.GREEN, Content.REV).darkImg;
            image.copyTo(mScr.submat(80, 261, 208, 329), image);

            // Sound effect switch
            info = i18n.label_snd();
            width = measureTextWidth(info);
            putText(info, 670 - width / 2, 60);
            image = mSndVol > 0.0f
                    ? mUno.findCard(Color.BLUE, Content.REV).image
                    : mUno.findCard(Color.BLUE, Content.REV).darkImg;
            image.copyTo(mScr.submat(80, 261, 610, 731), image);

            // Speed
            info = i18n.label_speed();
            width = measureTextWidth(info);
            putText(info, 1202 - width / 2, 60);
            image = mSpeed < 2
                    ? mUno.findCard(Color.RED, Content.NUM1).image
                    : mUno.findCard(Color.RED, Content.NUM1).darkImg;
            image.copyTo(mScr.submat(80, 261, 1012, 1133), image);
            image = mSpeed == 2
                    ? mUno.findCard(Color.YELLOW, Content.NUM2).image
                    : mUno.findCard(Color.YELLOW, Content.NUM2).darkImg;
            image.copyTo(mScr.submat(80, 261, 1142, 1263), image);
            image = mSpeed > 2
                    ? mUno.findCard(Color.GREEN, Content.NUM3).image
                    : mUno.findCard(Color.GREEN, Content.NUM3).darkImg;
            image.copyTo(mScr.submat(80, 261, 1272, 1393), image);

            if (status != Player.YOU) {
                // [Level] option: easy / hard
                info = i18n.label_level(mUno.getLevel());
                width = measureTextWidth(info);
                putText(i18n.label_leftArrow(), 208, 690);
                putText(info, 456 - width / 2, 690);
                putText(i18n.label_rightArrow(), 638, 690);

                // Rule settings
                // Initial cards
                info = i18n.label_initialCards(mUno.getInitialCards());
                width = measureTextWidth(info);
                putText(i18n.label_leftArrow(), 896, 690);
                putText(info, 1144 - width / 2, 690);
                putText(i18n.label_rightArrow(), 1326, 690);

                // Game Mode
                info = i18n.label_gameMode(mUno.getGameMode());
                width = measureTextWidth(info);
                putText(i18n.label_leftArrow(), 208, 760);
                putText(info, 456 - width / 2, 760);
                putText(i18n.label_rightArrow(), 638, 760);

                // Stacking
                info = i18n.label_stackRule(mUno.getStackRule());
                width = measureTextWidth(info);
                putText(i18n.label_leftArrow(), 896, 760);
                putText(info, 1144 - width / 2, 760);
                putText(i18n.label_rightArrow(), 1326, 760);

                // Force play switch
                i = mUno.getForcePlayRule();
                putText(i18n.label_forcePlay(), 208, 830);
                putText(i18n.btn_keep(i == 0), 896, 830);
                putText(i18n.btn_ask(i == 1), 1110, 830);
                putText(i18n.btn_play(i == 2), 1290, 830);
            }

            // Show screen
            Utils.matToBitmap(mScr, mBmp);
            mMainHandler.sendEmptyMessage(0); // -> handleMessage()
            return;
        }

        if (status == STAT_WELCOME) {
            // For welcome screen, show the start button and your score
            image = mUno.getBackImage();
            image.copyTo(mScr.submat(360, 541, 740, 861), image);
            width = measureTextWidth(i18n.label_score());
            putText(i18n.label_score(), 500 - width, 800);
            image = mScore < 0
                    ? mUno.getColoredWildImage(Color.NONE)
                    : mUno.findCard(Color.RED, Content.values()[mScore / 1000]).image;
            image.copyTo(mScr.submat(700, 881, 520, 641), image);
            i = Math.abs(mScore / 100 % 10);
            image = mUno.findCard(Color.BLUE, Content.values()[i]).image;
            image.copyTo(mScr.submat(700, 881, 660, 781), image);
            i = Math.abs(mScore / 10 % 10);
            image = mUno.findCard(Color.GREEN, Content.values()[i]).image;
            image.copyTo(mScr.submat(700, 881, 800, 921), image);
            i = Math.abs(mScore % 10);
            image = mUno.findCard(Color.YELLOW, Content.values()[i]).image;
            image.copyTo(mScr.submat(700, 881, 940, 1061), image);

            // Show screen
            Utils.matToBitmap(mScr, mBmp);
            mMainHandler.sendEmptyMessage(0); // -> handleMessage()
            return;
        }

        // Center: card deck & recent played card
        if ((area & 0x40) != 0x00) {
            if (area != 0xff) {
                image = mUno.getBackground().submat(270, 541, 270, 541);
                image.copyTo(mScr.submat(270, 541, 270, 541));
            }

            image = mUno.getBackImage();
            image.copyTo(mScr.submat(360, 541, 338, 459), image);
        }

        if ((area & 0x80) != 0x00) {
            recent = mUno.getRecentInfo();
            for (i = 0, x = 986; i < 4; ++i, x += 44) {
                if (recent[i].card == null) {
                    continue;
                } else if (recent[i].card.content == Content.WILD) {
                    image = mUno.getColoredWildImage(recent[i].color);
                } else if (recent[i].card.content == Content.WILD_DRAW4) {
                    image = mUno.getColoredWildDraw4Image(recent[i].color);
                } else {
                    image = recent[i].card.image;
                }

                image.copyTo(mScr.submat(360, 541, x, x + 121), image);
            }
        }

        // Left-top corner: remain / used
        if (area != 0xff) {
            image = mUno.getBackground().submat(6, 54, 20, 190);
            image.copyTo(mScr.submat(6, 54, 20, 190));
        }

        remain = mUno.getDeckCount();
        used = mUno.getUsedCount();
        info = i18n.label_remain_used(remain, used);
        putText(info, 20, 42);

        // Right-top corner: weak color of each player
        if (area != 0xff) {
            image = mUno.getBackground().submat(6, 54, 1427, 1580);
            image.copyTo(mScr.submat(6, 54, 1427, 1580));
        }

        info = i18n.label_weak(
                mUno.getPlayer(Player.COM2).getWeakColor().ordinal(),
                mUno.getPlayer(Player.COM3).getWeakColor().ordinal(),
                mUno.getPlayer(Player.COM1).getWeakColor().ordinal(),
                mUno.getPlayer(Player.YOU).getWeakColor().ordinal());
        width = measureTextWidth(info);
        putText(info, 1580 - width, 42);

        // Left-center: Hand cards of Player West (COM1)
        if ((area & 0x02) != 0x00) {
            if (area != 0xff) {
                image = mUno.getBackground().submat(96, 805, 20, 185);
                image.copyTo(mScr.submat(96, 805, 20, 185));
            }

            if (status == STAT_GAME_OVER && mWinner == Player.COM1) {
                // Played all hand cards, it's winner
                width = measureTextWidth("WIN");
                putText("[G]WIN", 80 - width / 2, 461);
            } else if (((mHideFlag >> 1) & 0x01) == 0x00) {
                Player p = mUno.getPlayer(Player.COM1);
                var h = p.getHand();

                size = h.size();
                width = 44 * Math.min(size, 13) + 136;
                for (i = 0; i < size; ++i) {
                    x = 20 + i / 13 * 44;
                    y = 450 - width / 2 + i % 13 * 44;
                    image = p.isOpen(i) ? h.get(i).image : mUno.getBackImage();
                    image.copyTo(mScr.submat(y, y + 181, x, x + 121), image);
                }

                if (size == 1) {
                    // Show "UNO" warning when only one card in hand
                    width = measureTextWidth("UNO");
                    putText("[Y]UNO", 80 - width / 2, 584);
                }
            }
        }

        // Top-center: Hand cards of Player North (COM2)
        if ((area & 0x04) != 0x00) {
            if (area != 0xff) {
                image = mUno.getBackground().submat(20, 201, 190, 1411);
                image.copyTo(mScr.submat(20, 201, 190, 1411));
            }

            if (status == STAT_GAME_OVER && mWinner == Player.COM2) {
                // Played all hand cards, it's winner
                width = measureTextWidth("WIN");
                putText("[G]WIN", 800 - width / 2, 121);
            } else if (((mHideFlag >> 2) & 0x01) == 0x00) {
                Player p = mUno.getPlayer(Player.COM2);
                var h = p.getHand();

                size = h.size();
                width = 44 * size + 76;
                for (i = 0, x = 800 - width / 2; i < size; ++i, x += 44) {
                    image = p.isOpen(i) ? h.get(i).image : mUno.getBackImage();
                    image.copyTo(mScr.submat(20, 201, x, x + 121), image);
                }

                if (size == 1) {
                    // Show "UNO" warning when only one card in hand
                    width = measureTextWidth("UNO");
                    putText("[Y]UNO", 720 - width, 121);
                }
            }
        }

        // Right-center: Hand cards of Player East (COM3)
        if ((area & 0x08) != 0x00) {
            if (area != 0xff) {
                image = mUno.getBackground().submat(96, 805, 1416, 1581);
                image.copyTo(mScr.submat(96, 805, 1416, 1581));
            }

            if (status == STAT_GAME_OVER && mWinner == Player.COM3) {
                // Played all hand cards, it's winner
                width = measureTextWidth("WIN");
                putText("[G]WIN", 1520 - width / 2, 461);
            } else if (((mHideFlag >> 3) & 0x01) == 0x00) {
                Player p = mUno.getPlayer(Player.COM3);
                var h = p.getHand();

                size = h.size();
                width = 44 * Math.min(size, 13) + 136;
                for (i = 13; i < size; ++i) {
                    x = 1416;
                    y = 450 - width / 2 + (i - 13) * 44;
                    image = p.isOpen(i) ? h.get(i).image : mUno.getBackImage();
                    image.copyTo(mScr.submat(y, y + 181, x, x + 121), image);
                }

                for (i = 0; i < 13 && i < size; ++i) {
                    x = 1460;
                    y = 450 - width / 2 + i * 44;
                    image = p.isOpen(i) ? h.get(i).image : mUno.getBackImage();
                    image.copyTo(mScr.submat(y, y + 181, x, x + 121), image);
                }

                if (size == 1) {
                    // Show "UNO" warning when only one card in hand
                    width = measureTextWidth("UNO");
                    putText("[Y]UNO", 1520 - width / 2, 584);
                }
            }
        }

        // Bottom: Your hand cards
        if ((area & 0x01) != 0x00) {
            if (area != 0xff) {
                image = mUno.getBackground().submat(680, 881, 190, 1411);
                image.copyTo(mScr.submat(680, 881, 190, 1411));
            }

            if (status == STAT_GAME_OVER && mWinner == Player.YOU) {
                // Played all hand cards, it's winner
                width = measureTextWidth("WIN");
                putText("[G]WIN", 800 - width / 2, 801);
            } else if ((mHideFlag & 0x01) == 0x00) {
                // Show your all hand cards
                var h = mUno.getHandOf(Player.YOU);

                size = h.size();
                width = 44 * size + 76;
                for (i = 0, x = 800 - width / 2; i < size; ++i, x += 44) {
                    if (status == STAT_GAME_OVER
                            || (status == Player.YOU && mUno.isLegalToPlay(h.get(i)))
                            || (status == STAT_ASK_KEEP_PLAY && i == mIdxChoice)) {
                        image = h.get(i).image;
                    } else {
                        image = h.get(i).darkImg;
                    }

                    y = i == mIdxChoice ? 680 : 700;
                    image.copyTo(mScr.submat(y, y + 181, x, x + 121), image);
                }

                if (size == 1) {
                    // Show "UNO" warning when only one card in hand
                    putText("[Y]UNO", 880, 801);
                }
            }
        }

        // Extra sectors in special status
        switch (status) {
            case STAT_WILD_COLOR:
                // Need to specify the following legal color after played a
                // wild card. Draw color sectors in the center of screen
                center = new Point(405, 405);
                axes = new Size(135, 135);

                // Draw blue sector

                // Draw blue sector
                Imgproc.ellipse(
                        /* img        */ mScr,
                        /* center     */ center,
                        /* axes       */ axes,
                        /* angle      */ 0,
                        /* startAngle */ 0,
                        /* endAngle   */ -90,
                        /* color      */ RGB_BLUE,
                        /* thickness  */ -1,
                        /* lineType   */ Imgproc.LINE_AA
                );

                // Draw green sector
                Imgproc.ellipse(
                        /* img        */ mScr,
                        /* center     */ center,
                        /* axes       */ axes,
                        /* angle      */ 0,
                        /* startAngle */ 0,
                        /* endAngle   */ 90,
                        /* color      */ RGB_GREEN,
                        /* thickness  */ -1,
                        /* lineType   */ Imgproc.LINE_AA
                );

                // Draw red sector
                Imgproc.ellipse(
                        /* img        */ mScr,
                        /* center     */ center,
                        /* axes       */ axes,
                        /* angle      */ 180,
                        /* startAngle */ 0,
                        /* endAngle   */ 90,
                        /* color      */ RGB_RED,
                        /* thickness  */ -1,
                        /* lineType   */ Imgproc.LINE_AA
                );

                // Draw yellow sector
                Imgproc.ellipse(
                        /* img        */ mScr,
                        /* center     */ center,
                        /* axes       */ axes,
                        /* angle      */ 180,
                        /* startAngle */ 0,
                        /* endAngle   */ -90,
                        /* color      */ RGB_YELLOW,
                        /* thickness  */ -1,
                        /* lineType   */ Imgproc.LINE_AA
                );
                break;

            case STAT_DOUBT_WILD4:
            case STAT_ASK_KEEP_PLAY:
                // Ask whether you want to challenge your previous player
                center = new Point(405, 405);
                axes = new Size(135, 135);

                // Draw YES button
                Imgproc.ellipse(
                        /* img        */ mScr,
                        /* center     */ center,
                        /* axes       */ axes,
                        /* angle      */ 0,
                        /* startAngle */ 0,
                        /* endAngle   */ -180,
                        /* color      */ RGB_GREEN,
                        /* thickness  */ -1,
                        /* lineType   */ Imgproc.LINE_AA
                );
                width = measureTextWidth(i18n.label_yes());
                putText(i18n.label_yes(), 405 - width / 2, 358);

                // Draw NO button
                Imgproc.ellipse(
                        /* img        */ mScr,
                        /* center     */ center,
                        /* axes       */ axes,
                        /* angle      */ 0,
                        /* startAngle */ 0,
                        /* endAngle   */ 180,
                        /* color      */ RGB_RED,
                        /* thickness  */ -1,
                        /* lineType   */ Imgproc.LINE_AA
                );
                width = measureTextWidth(i18n.label_no());
                putText(i18n.label_no(), 405 - width / 2, 472);
                break;

            case STAT_SEVEN_TARGET:
                // Ask the target you want to swap hand cards with
                center = new Point(405, 405);
                axes = new Size(135, 135);

                // Draw west sector (red)
                Imgproc.ellipse(
                        /* img        */ mScr,
                        /* center     */ center,
                        /* axes       */ axes,
                        /* angle      */ 90,
                        /* startAngle */ 0,
                        /* endAngle   */ 120,
                        /* color      */ RGB_RED,
                        /* thickness  */ -1,
                        /* lineType   */ Imgproc.LINE_AA
                );
                width = measureTextWidth("W");
                putText("W", 338 - width / 2, 440);

                // Draw east sector (green)
                Imgproc.ellipse(
                        /* img        */ mScr,
                        /* center     */ center,
                        /* axes       */ axes,
                        /* angle      */ 90,
                        /* startAngle */ 0,
                        /* endAngle   */ -120,
                        /* color      */ RGB_GREEN,
                        /* thickness  */ -1,
                        /* lineType   */ Imgproc.LINE_AA
                );
                width = measureTextWidth("E");
                putText("E", 472 - width / 2, 440);

                // Draw north sector (yellow)
                Imgproc.ellipse(
                        /* img        */ mScr,
                        /* center     */ center,
                        /* axes       */ axes,
                        /* angle      */ -150,
                        /* startAngle */ 0,
                        /* endAngle   */ 120,
                        /* color      */ RGB_YELLOW,
                        /* thickness  */ -1,
                        /* lineType   */ Imgproc.LINE_AA
                );
                width = measureTextWidth("N");
                putText("N", 405 - width / 2, 360);
                break;

            default:
                break;
        }

        // Show screen
        Utils.matToBitmap(mScr, mBmp);
        mMainHandler.sendEmptyMessage(0); // -> handleMessage()
    }

    /**
     * Draw [mBmp] on the window. Called by system.
     */
    @Override
    public boolean handleMessage(@NonNull Message message) {
        mImgScreen.setImageBitmap(mBmp);
        return true;
    }

    /**
     * Triggered when a touch event occurred. Called by system.
     *
     * @param v     Touch event occurred on which view object.
     * @param event Which event occurred. Call event.getAction() to get the type
     *              of occurred touch event, such as MotionEvent.ACTION_DOWN.
     * @return True because the touch events will be handled by our listener.
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        boolean handled = event.getAction() == MotionEvent.ACTION_DOWN;

        if (handled) {
            int x = (int) (event.getX() * 1600 / v.getWidth());
            int y = (int) (event.getY() * 900 / v.getHeight());
            Message message = mSubHandler.obtainMessage(0, x, y);

            mSubHandler.sendMessage(message);
        }

        return handled;
    }

    /**
     * Triggered when a touch event occurred.
     * Called by onTouch(View, MotionEvent) method, and handled by this method.
     *
     * @param message Touch on where.
     *                Read message.arg1 to get the X coordinate.
     *                Read message.arg2 to get the Y coordinate.
     * @return True because the touch events will be handled by us.
     */
    boolean handleMessage2(Message message) {
        int x = message.arg1, y = message.arg2;

        if (844 <= y && y <= 880 && 20 <= x && x <= 200) {
            // <SETTINGS> button
            if (mStatus == Player.YOU
                    || mStatus == STAT_WELCOME
                    || mStatus == STAT_GAME_OVER) {
                mInSettings ^= true;
                setStatus(mStatus);
            }
        } else if (mInSettings) {
            // Do special behaviors when configuring game settings
            if (80 <= y && y <= 260) {
                if (208 <= x && x <= 328) {
                    // BGM switch
                    mBgmVol = mBgmVol > 0 ? 0.0f : 0.5f;
                    mMediaPlay.setVolume(mBgmVol, mBgmVol);
                    setStatus(mStatus);
                } else if (610 <= x && x <= 730) {
                    // SND switch
                    mSndVol = mSndVol > 0 ? 0.0f : 0.5f;
                    setStatus(mStatus);
                    if (mSndVol > 0) {
                        mSoundPool.play(sndPlay, mSndVol, mSndVol, 1, 0, 1.0f);
                    }
                } else if (1012 <= x && x <= 1132) {
                    // Speed = 1
                    mSpeed = 1;
                    setStatus(mStatus);
                } else if (1142 <= x && x <= 1262) {
                    // Speed = 2
                    mSpeed = 2;
                    setStatus(mStatus);
                } else if (1272 <= x && x <= 1392) {
                    // Speed = 3
                    mSpeed = 3;
                    setStatus(mStatus);
                }
            } else if (654 <= y && y <= 690 && mStatus != Player.YOU) {
                if (208 <= x && x <= 273) {
                    // Level EASY
                    mUno.setLevel(Uno.LEVEL_EASY);
                    setStatus(mStatus);
                } else if (638 <= x && x <= 703) {
                    // Level HARD
                    mUno.setLevel(Uno.LEVEL_HARD);
                    setStatus(mStatus);
                } else if (896 <= x && x <= 961) {
                    // Decrease initial cards
                    mUno.decreaseInitialCards();
                    setStatus(mStatus);
                } else if (1326 <= x && x <= 1391) {
                    // Increase initial cards
                    mUno.increaseInitialCards();
                    setStatus(mStatus);
                }
            } else if (724 <= y && y <= 760 && mStatus != Player.YOU) {
                if (208 <= x && x <= 273) {
                    // Game mode, backward
                    mUno.setGameMode(mUno.getGameMode() - 1);
                    setStatus(mStatus);
                } else if (638 <= x && x <= 703) {
                    // Game mode, forward
                    mUno.setGameMode(mUno.getGameMode() + 1);
                    setStatus(mStatus);
                } else if (896 <= x && x <= 961) {
                    // Stacking, backward
                    mUno.setStackRule(mUno.getStackRule() - 1);
                    setStatus(mStatus);
                } else if (1326 <= x && x <= 1391) {
                    // Stacking, forward
                    mUno.setStackRule(mUno.getStackRule() + 1);
                    setStatus(mStatus);
                }
            } else if (794 <= y && y <= 830 && mStatus != Player.YOU) {
                if (896 <= x && x <= 997) {
                    // Force play, <KEEP> button
                    mUno.setForcePlayRule(0);
                    setStatus(mStatus);
                } else if (1110 <= x && x <= 1194) {
                    // Force play, <ASK> button
                    mUno.setForcePlayRule(1);
                    setStatus(mStatus);
                } else if (1290 <= x && x <= 1391) {
                    // Force play, <PLAY> button
                    mUno.setForcePlayRule(2);
                    setStatus(mStatus);
                }
            }
        } else if (844 <= y && y <= 880 && 1450 <= x && x <= 1580) {
            // <AUTO> button
            // In player's action, automatically play or draw cards by AI
            if (mStatus == Player.YOU && !mAuto) {
                mAuto = true;
                setStatus(mStatus);
            }
        } else {
            switch (mStatus) {
                case STAT_WELCOME:
                    if (360 <= y && y <= 540 && 740 <= x && x <= 860) {
                        // UNO button, start a new game
                        setStatus(STAT_NEW_GAME);
                    }
                    break;

                case Player.YOU:
                    if (mAuto) {
                        // Do operations automatically by AI strategies
                        break;
                    } else if (700 <= y && y <= 880) {
                        var h = mUno.getHandOf(Player.YOU);
                        int size = h.size();
                        int width = 44 * size + 76;
                        int startX = 800 - width / 2;

                        if (startX <= x && x <= startX + width) {
                            // Hand card area
                            // Calculate which card clicked by the X-coordinate
                            int index = Math.min((x - startX) / 44, size - 1);
                            Card card = h.get(index);

                            // Try to play it
                            if (index != mIdxChoice) {
                                mIdxChoice = index;
                                setStatus(mStatus);
                            } else if (mUno.isLegalToPlay(card)) {
                                if (!card.isWild() || size < 2) {
                                    setStatus(play(index, h.get(index).color));
                                } else if (mUno.getStackRule() != 2
                                        || card.content != Content.WILD_DRAW4) {
                                    setStatus(STAT_WILD_COLOR);
                                } else {
                                    setStatus(play(index, mUno.lastColor()));
                                }
                            }
                        } else {
                            // Blank area, cancel your selection
                            mIdxChoice = -1;
                            setStatus(mStatus);
                        }
                    } else if (360 <= y && y <= 540 && 338 <= x && x <= 458) {
                        // Card deck area, draw a card
                        setStatus(draw());
                    }
                    break;

                case STAT_WILD_COLOR:
                    if (310 < y && y < 405) {
                        if (310 < x && x < 405) {
                            // Red sector
                            setStatus(play(mIdxChoice, Color.RED));
                        } else if (405 < x && x < 500) {
                            // Blue sector
                            setStatus(play(mIdxChoice, Color.BLUE));
                        }
                    } else if (405 < y && y < 500) {
                        if (310 < x && x < 405) {
                            // Yellow sector
                            setStatus(play(mIdxChoice, Color.YELLOW));
                        } else if (405 < x && x < 500) {
                            // Green sector
                            setStatus(play(mIdxChoice, Color.GREEN));
                        }
                    }
                    break;

                case STAT_DOUBT_WILD4:
                    // Asking if you want to challenge your previous player
                    if (310 < x && x < 500) {
                        if (310 < y && y < 405) {
                            // YES button, challenge wild +4
                            setStatus(onChallenge());
                        } else if (405 < y && y < 500) {
                            // NO button, do not challenge wild +4
                            mUno.switchNow();
                            setStatus(draw(4, /* force */ true));
                        }
                    }
                    break;

                case STAT_ASK_KEEP_PLAY:
                    if (310 < x && x < 500 && 405 < y && y < 500) {
                        // No button, keep the drawn card
                        mIdxChoice = -1;
                        setStatus(STAT_IDLE);
                        refreshScreen(i18n.act_pass(Player.YOU));
                        threadWait(750);
                        setStatus(mUno.switchNow());
                    } else if (310 < x && x < 500 && 310 < y && y < 405) {
                        // YES button, play the drawn card
                        var h = mUno.getHandOf(Player.YOU);
                        Card card = h.get(mIdxChoice);

                        if (!card.isWild() || h.size() < 2) {
                            setStatus(play(mIdxChoice, card.color));
                        } else if (mUno.getStackRule() != 2
                                || card.content != Content.WILD_DRAW4) {
                            setStatus(STAT_WILD_COLOR);
                        } else {
                            setStatus(play(mIdxChoice, mUno.lastColor()));
                        }
                    } else if (700 <= y && y <= 880) {
                        var h = mUno.getHandOf(Player.YOU);
                        int size = h.size();
                        int width = 44 * size + 76;
                        int startX = 800 - width / 2;
                        Card card = h.get(mIdxChoice);
                        int index = Math.min((x - startX) / 44, size - 1);

                        if (!(startX <= x && x <= startX + width)
                                || index != mIdxChoice) {
                            break;
                        }

                        if (!card.isWild() || h.size() < 2) {
                            setStatus(play(mIdxChoice, card.color));
                        } else if (mUno.getStackRule() != 2
                                || card.content != Content.WILD_DRAW4) {
                            setStatus(STAT_WILD_COLOR);
                        } else {
                            setStatus(play(mIdxChoice, mUno.lastColor()));
                        }
                    }
                    break;

                case STAT_SEVEN_TARGET:
                    if (288 < y && y < 366) {
                        if (338 < x && x < 472) {
                            // North sector
                            setStatus(swapWith(Player.COM2));
                        }
                    } else if (405 < y && y < 500) {
                        if (310 < x && x < 405) {
                            // West sector
                            setStatus(swapWith(Player.COM1));
                        } else if (405 < x && x < 500) {
                            // East sector
                            setStatus(swapWith(Player.COM3));
                        }
                    }
                    break;

                case STAT_GAME_OVER:
                    if (360 <= y && y <= 540 && 338 <= x && x <= 458) {
                        // Card deck area, start a new game
                        setStatus(STAT_NEW_GAME);
                    }
                    break;

                default:
                    break;
            }
        }

        return true;
    }

    /**
     * The unique AI entry point.
     *
     * @return Next status value.
     */
    int requestAI() {
        Pair<Integer, Color> ret;

        setStatus(STAT_IDLE);
        ret = mUno.getLevel() == Uno.LEVEL_EASY
                ? AI.easyAI_bestCardIndex4NowPlayer()
                : mUno.getGameMode() == Uno.MODE_NORMAL
                ? AI.hardAI_bestCardIndex4NowPlayer()
                : mUno.getGameMode() == Uno.MODE_2VS2
                ? AI.teamAI_bestCardIndex4NowPlayer()
                : AI.sevenZeroAI_bestCardIndex4NowPlayer();
        return ret.first >= 0 ? play(ret.first, ret.second) : draw();
    }

    /**
     * Shortcut of draw(1, false).
     */
    int draw() {
        return draw(/* count */ 1, /* force */ false);
    }

    /**
     * The player in action draw one or more cards.
     *
     * @param count How many cards to draw.
     * @param force Pass true if the specified player is required to draw cards,
     *              i.e. previous player played a [+2] or [wild +4] to let this
     *              player draw cards. Or false if the specified player draws a
     *              card by themselves in their action.
     * @return Next status value.
     */
    int draw(int count, boolean force) {
        Card card;
        String message;
        int i, index, now, size, width, flag;

        setStatus(STAT_IDLE);
        if (mUno.getStackCount() > 0) {
            count = mUno.getStackCount();
            force = true;
        }

        index = -1;
        card = null;
        mIdxChoice = -1;
        now = mUno.getNow();
        flag = now == Player.YOU ? 0xff : 0x01 << now;
        for (i = 0; i < count; ++i) {
            index = mUno.draw(now, force);
            if (index < 0) {
                message = i18n.info_cannotDraw(now, Uno.MAX_HOLD_CARDS);
                refreshScreen(message, flag);
                break;
            }

            card = mUno.getHandOf(now).get(index);
            size = mUno.getHandOf(now).size();
            mLayer[0].x1 = 338;
            mLayer[0].y1 = 360;
            switch (now) {
                case Player.COM1:
                    width = 44 * Math.min(size, 13) + 136;
                    mLayer[0].elem = mUno.getBackImage();
                    mLayer[0].x2 = 20 + index / 13 * 44;
                    mLayer[0].y2 = 450 - width / 2 + index % 13 * 44;
                    message = i18n.act_drawCardCount(now, count);
                    break;

                case Player.COM2:
                    width = 44 * size + 76;
                    mLayer[0].elem = mUno.getBackImage();
                    mLayer[0].x2 = 800 - width / 2 + 44 * index;
                    mLayer[0].y2 = 20;
                    message = i18n.act_drawCardCount(now, count);
                    break;

                case Player.COM3:
                    width = 44 * Math.min(size, 13) + 136;
                    mLayer[0].elem = mUno.getBackImage();
                    mLayer[0].x2 = 1460 - index / 13 * 44;
                    mLayer[0].y2 = 450 - width / 2 + index % 13 * 44;
                    message = i18n.act_drawCardCount(now, count);
                    break;

                default:
                    width = 44 * size + 76;
                    mLayer[0].elem = card.image;
                    mLayer[0].x2 = 800 - width / 2 + 44 * index;
                    mLayer[0].y2 = 700;
                    message = i18n.act_drawCard(now, card.name);
                    break;
            }

            mSoundPool.play(sndDraw, mSndVol, mSndVol, 1, 0, 1.0f);
            animate(1, mLayer);
            refreshScreen(message, flag);
            threadWait(300);
        }

        threadWait(750);
        if (count == 1
                && card != null
                && mUno.getForcePlayRule() != 0
                && mUno.isLegalToPlay(card)) {
            // Player drew one card by themselves, the drawn card
            // can be played immediately if it's legal to play
            if (!card.isWild() && (mAuto || now != Player.YOU)) {
                now = play(index, card.color);
            } else if (card.isWild() && (mAuto || now != Player.YOU)) {
                now = play(index, AI.calcBestColor4NowPlayer());
            } else if (mUno.getForcePlayRule() == 1) {
                // Store index value as global value. This value
                // will be used after the wild color determined.
                mIdxChoice = index;
                now = STAT_ASK_KEEP_PLAY;
            } else if (!card.isWild()) {
                // Force play a non-wild card
                now = play(index, card.color);
            } else if (mUno.getStackRule() == 2
                    && card.content == Content.WILD_DRAW4) {
                // Force play a Wild +4 card, but do not change the next color
                now = play(index, mUno.lastColor());
            } else {
                // Force play a Wild / Wild +4 card, and change the next color
                mIdxChoice = index;
                now = STAT_WILD_COLOR;
            }
        } else {
            refreshScreen(i18n.act_pass(now), 0x00);
            threadWait(750);
            now = mUno.switchNow();
        }

        return now;
    }

    /**
     * The player in action play a card.
     *
     * @param index Play which card. Pass the corresponding card's index of the
     *              player's hand cards.
     * @param color Optional, available when the card to play is a wild card.
     *              Pass the specified following legal color.
     * @return Next status value.
     */
    int play(int index, Color color) {
        Card card;
        int c, now, size, width, next, flag;

        setStatus(STAT_IDLE);
        now = mUno.getNow();
        size = mUno.getHandOf(now).size();
        if (mUno.getStackRule() == 2
                && mUno.getHandOf(now).get(index).content == Content.WILD_DRAW4) {
            color = mUno.lastColor();
        }

        card = mUno.play(now, index, color);
        mIdxChoice = -1;
        mSoundPool.play(sndPlay, mSndVol, mSndVol, 1, 0, 1.0f);
        if (size == 2) {
            mSoundPool.play(sndUno, mSndVol, mSndVol, 1, 0, 1.0f);
        }

        if (card != null) {
            mLayer[0].elem = card.image;
            switch (now) {
                case Player.COM1:
                    width = 44 * Math.min(size, 13) + 136;
                    mLayer[0].x1 = 160 + index / 13 * 44;
                    mLayer[0].y1 = 450 - width / 2 + index % 13 * 44;
                    break;

                case Player.COM2:
                    width = 44 * size + 76;
                    mLayer[0].x1 = 800 - width / 2 + 44 * index;
                    mLayer[0].y1 = 50;
                    break;

                case Player.COM3:
                    width = 44 * Math.min(size, 13) + 136;
                    mLayer[0].x1 = 1320 - index / 13 * 44;
                    mLayer[0].y1 = 450 - width / 2 + index % 13 * 44;
                    break;

                default:
                    width = 44 * size + 76;
                    mLayer[0].x1 = 800 - width / 2 + 44 * index;
                    mLayer[0].y1 = 680;
                    break;
            }

            mLayer[0].x2 = 1118;
            mLayer[0].y2 = 360;
            animate(1, mLayer);
            if (size == 1) {
                // The player in action becomes winner when they played the
                // final card in their hand successfully
                if (mUno.getGameMode() == Uno.MODE_2VS2
                        && (now == Player.YOU || now == Player.COM2)) {
                    mDiff = mUno.getPlayer(Player.COM1).getHandScore()
                            + mUno.getPlayer(Player.COM1).getHandScore()
                            + mUno.getPlayer(Player.COM3).getHandScore()
                            + mUno.getPlayer(Player.COM3).getHandScore();
                    mScore = Math.min(9999, 200 + mScore + mDiff);
                    mSoundPool.play(sndWin, mSndVol, mSndVol, 1, 0, 1.0f);
                } else if (mUno.getGameMode() == Uno.MODE_2VS2
                        && (now == Player.COM1 || now == Player.COM3)) {
                    mDiff = -mUno.getPlayer(Player.YOU).getHandScore()
                            - mUno.getPlayer(Player.YOU).getHandScore()
                            - mUno.getPlayer(Player.COM2).getHandScore()
                            - mUno.getPlayer(Player.COM2).getHandScore();
                    mScore = Math.max(-999, 200 + mScore + mDiff);
                    mSoundPool.play(sndLose, mSndVol, mSndVol, 1, 0, 1.0f);
                } else if (now == Player.YOU) {
                    mDiff = mUno.getPlayer(Player.COM1).getHandScore()
                            + mUno.getPlayer(Player.COM2).getHandScore()
                            + mUno.getPlayer(Player.COM3).getHandScore();
                    mScore = Math.min(9999, 200 + mScore + mDiff);
                    mSoundPool.play(sndWin, mSndVol, mSndVol, 1, 0, 1.0f);
                } else {
                    mDiff = -mUno.getPlayer(Player.YOU).getHandScore();
                    mScore = Math.max(-999, 200 + mScore + mDiff);
                    mSoundPool.play(sndLose, mSndVol, mSndVol, 1, 0, 1.0f);
                }

                mAuto = false;
                mWinner = now;
                now = STAT_GAME_OVER;
            } else {
                // When the played card is an action card or a wild card,
                // do the necessary things according to the game rule
                flag = now == Player.YOU ? 0xe1 : (1 << now) | 0x80;
                switch (card.content) {
                    case DRAW2:
                        next = mUno.switchNow();
                        if (mUno.getStackRule() != 0) {
                            c = mUno.getStackCount();
                            refreshScreen(i18n.act_playDraw2(now, next, c), flag);
                            threadWait(1500);
                            now = next;
                        } else {
                            refreshScreen(i18n.act_playDraw2(now, next, 2), flag);
                            threadWait(1500);
                            now = draw(2, /* force */ true);
                        }
                        break;

                    case SKIP:
                        next = mUno.switchNow();
                        refreshScreen(i18n.act_playSkip(now, next), flag);
                        threadWait(1500);
                        now = mUno.switchNow();
                        break;

                    case REV:
                        mUno.switchDirection();
                        refreshScreen(i18n.act_playRev(now));
                        threadWait(1500);
                        now = mUno.switchNow();
                        break;

                    case WILD:
                        refreshScreen(i18n.act_playWild(now, color.ordinal()), flag);
                        threadWait(1500);
                        now = mUno.switchNow();
                        break;

                    case WILD_DRAW4:
                        if (mUno.getStackRule() == 2) {
                            next = mUno.switchNow();
                            c = mUno.getStackCount();
                            refreshScreen(i18n.act_playDraw2(now, next, c), flag);
                            threadWait(1500);
                            now = next;
                        } else {
                            next = mUno.getNext();
                            refreshScreen(i18n.act_playWildDraw4(now, next), flag);
                            threadWait(1500);
                            now = STAT_DOUBT_WILD4;
                        }
                        break;

                    case NUM7:
                        if (mUno.getGameMode() == Uno.MODE_7_0) {
                            refreshScreen(i18n.act_playCard(now, card.name), flag);
                            threadWait(750);
                            now = STAT_SEVEN_TARGET;
                            break;
                        } // fallthrough

                    case NUM0:
                        if (mUno.getGameMode() == Uno.MODE_7_0) {
                            refreshScreen(i18n.act_playCard(now, card.name), flag);
                            threadWait(750);
                            now = cycle();
                            break;
                        } // fallthrough

                    default:
                        refreshScreen(i18n.act_playCard(now, card.name), flag);
                        threadWait(1500);
                        now = mUno.switchNow();
                        break;
                }
            }
        }

        return now;
    }

    /**
     * Triggered on challenge chance. When a player played a [wild +4], the next
     * player can challenge the legality. Only when you have no cards that match
     * the previous played card's color, you can play a [wild +4].
     * Next player does not challenge: next player draw 4 cards;
     * Challenge success: current player draw 4 cards;
     * Challenge failure: next player draw 6 cards.
     *
     * @return Next status value.
     */
    int onChallenge() {
        String info;
        int now, challenger;
        boolean challengeSuccess;

        setStatus(STAT_IDLE);
        now = mUno.getNow();
        challenger = mUno.getNext();
        challengeSuccess = mUno.challenge(now);
        info = i18n.info_challenge(challenger, now, mUno.next2lastColor().ordinal());
        refreshScreen(info, (1 << now) | 0x40);
        threadWait(1500);
        if (challengeSuccess) {
            // Challenge success, who played [wild +4] draws 4 cards
            refreshScreen(i18n.info_challengeSuccess(now), 0x00);
            threadWait(1500);
            now = draw(4, /* force */ true);
        } else {
            // Challenge failure, challenger draws 6 cards
            refreshScreen(i18n.info_challengeFailure(challenger), 0x00);
            threadWait(1500);
            mUno.switchNow();
            now = draw(6, /* force */ true);
        }

        return now;
    }

    /**
     * The player in action swap hand cards with another player.
     *
     * @param whom Swap with whom. Must be one of the following:
     *             Player::YOU, Player::COM1, Player::COM2, Player::COM3
     * @return Next status value.
     */
    int swapWith(int whom) {
        int[] x = {740, 160, 740, 1320};
        int[] y = {670, 360, 50, 360};
        int curr, flag;

        setStatus(STAT_IDLE);
        curr = mUno.getNow();
        mHideFlag = (1 << curr) | (1 << whom);
        flag = (1 << curr) | (1 << whom) | (curr == Player.YOU ? 0x40 : 0x00);
        refreshScreen(i18n.info_7_swap(curr, whom), flag);
        mLayer[0].elem = mLayer[1].elem = mUno.getBackImage();
        mLayer[0].x1 = x[curr];
        mLayer[0].y1 = y[curr];
        mLayer[0].x2 = x[whom];
        mLayer[0].y2 = y[whom];
        mLayer[1].x1 = x[whom];
        mLayer[1].y1 = y[whom];
        mLayer[1].x2 = x[curr];
        mLayer[1].y2 = y[curr];
        animate(2, mLayer);
        mHideFlag = 0x00;
        mUno.swap(curr, whom);
        refreshScreen(i18n.info_7_swap(curr, whom), flag & ~0x40);
        threadWait(1500);
        return mUno.switchNow();
    }

    /**
     * In 7-0 rule, when a zero card is put down, everyone need to pass
     * the hand cards to the next player.
     *
     * @return Next status value.
     */
    int cycle() {
        int[] x = {740, 160, 740, 1320};
        int[] y = {670, 360, 50, 360};
        int curr, next, oppo, prev;

        setStatus(STAT_IDLE);
        mHideFlag = 0x0f;
        refreshScreen(i18n.info_0_rotate(), 0x0f);
        curr = mUno.getNow();
        next = mUno.getNext();
        oppo = mUno.getOppo();
        prev = mUno.getPrev();
        mLayer[0].elem = mUno.getBackImage();
        mLayer[0].x1 = x[curr];
        mLayer[0].y1 = y[curr];
        mLayer[0].x2 = x[next];
        mLayer[0].y2 = y[next];
        mLayer[1].elem = mUno.getBackImage();
        mLayer[1].x1 = x[next];
        mLayer[1].y1 = y[next];
        mLayer[1].x2 = x[oppo];
        mLayer[1].y2 = y[oppo];
        mLayer[2].elem = mUno.getBackImage();
        mLayer[2].x1 = x[oppo];
        mLayer[2].y1 = y[oppo];
        mLayer[2].x2 = x[prev];
        mLayer[2].y2 = y[prev];
        mLayer[3].elem = mUno.getBackImage();
        mLayer[3].x1 = x[prev];
        mLayer[3].y1 = y[prev];
        mLayer[3].x2 = x[curr];
        mLayer[3].y2 = y[curr];
        animate(4, mLayer);
        mHideFlag = 0x00;
        mUno.cycle();
        refreshScreen(i18n.info_0_rotate(), 0x0f);
        threadWait(1500);
        return mUno.switchNow();
    }

    /**
     * Do uniform motion for objects from somewhere to somewhere.
     * NOTE: This function does not draw the last frame. After animation,
     * you need to call refreshScreen() function to draw the last frame.
     *
     * @param layerCount Move how many objects at the same time.
     * @param layer      Describe your movements by AnimateLayer objects.
     *                   Specifying parameters in AnimateLayer object to
     *                   describe your expected movements, such as:
     *                   [elem] Move which object.
     *                   [x1]   The object's start X coordinate.
     *                   [y1]   The object's start Y coordinate.
     *                   [x2]   The object's end X coordinate.
     *                   [y2]   The object's end Y coordinate.
     */
    void animate(int layerCount, AnimateLayer[] layer) {
        for (int i = 0; i < 10; ++i) {
            for (int j = 0; j < layerCount; ++j) {
                int x1 = layer[j].x1 + (layer[j].x2 - layer[j].x1) * i / 10;
                int y1 = layer[j].y1 + (layer[j].y2 - layer[j].y1) * i / 10;
                int x2 = x1 + layer[j].elem.cols();
                int y2 = y1 + layer[j].elem.rows();
                Mat roi1 = mScr.submat(y1, y2, x1, x2);
                Mat roi2 = mBackup[j].submat(y1, y2, x1, x2);
                roi1.copyTo(roi2);
            }

            for (int j = 0; j < layerCount; ++j) {
                int x1 = layer[j].x1 + (layer[j].x2 - layer[j].x1) * i / 10;
                int y1 = layer[j].y1 + (layer[j].y2 - layer[j].y1) * i / 10;
                int x2 = x1 + layer[j].elem.cols();
                int y2 = y1 + layer[j].elem.rows();
                layer[j].elem.copyTo(mScr.submat(y1, y2, x1, x2), layer[j].elem);
            }

            Utils.matToBitmap(mScr, mBmp);
            mMainHandler.sendEmptyMessage(0); // -> handleMessage()
            threadWait(15);
            for (int j = 0; j < layerCount; ++j) {
                int x1 = layer[j].x1 + (layer[j].x2 - layer[j].x1) * i / 10;
                int y1 = layer[j].y1 + (layer[j].y2 - layer[j].y1) * i / 10;
                int x2 = x1 + layer[j].elem.cols();
                int y2 = y1 + layer[j].elem.rows();
                Mat roi1 = mScr.submat(y1, y2, x1, x2);
                Mat roi2 = mBackup[j].submat(y1, y2, x1, x2);
                roi2.copyTo(roi1);
            }
        }
    }

    /**
     * Triggered when activity loses focus.
     */
    @Override
    protected void onPause() {
        if (OPENCV_INIT_SUCCESS) {
            getSharedPreferences("UnoStat", Context.MODE_PRIVATE)
                    .edit()
                    .putInt("score", Math.max(-999, mScore))
                    .putInt("level", mUno.getLevel())
                    .putInt("gameMode", mUno.getGameMode())
                    .putInt("stackRule", mUno.getStackRule())
                    .putInt("initialCards", mUno.getInitialCards())
                    .putInt("forcePlayRule", mUno.getForcePlayRule())
                    .putFloat("sndVol", mSndVol)
                    .putFloat("bgmVol", mBgmVol)
                    .putInt("speed", mSpeed)
                    .apply();
            mSndVol = 0.0f;
            mMediaPlay.pause();
        }

        super.onPause();
    }

    /**
     * Triggered when application finishes.
     */
    @Override
    protected void onDestroy() {
        if (OPENCV_INIT_SUCCESS) {
            mSoundPool.release();
            if (mSubHandler != null) {
                mSubHandler.removeCallbacksAndMessages(null);
                mSubHandler.getLooper().quit();
            }
        }

        mMainHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    /**
     * Unsupported Device Dialog.
     */
    public static class UnsupportedDeviceDialog extends DialogFragment
            implements DialogInterface.OnClickListener {
        /**
         * Triggered when dialog box created.
         *
         * @return Created dialog object.
         */
        @NonNull
        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            return new AlertDialog.Builder(requireActivity())
                    .setCancelable(false)
                    .setTitle(R.string.app_name)
                    .setMessage(R.string.dlgUnsupportedDeviceMsg)
                    .setIcon(android.R.drawable.ic_dialog_info)
                    .setPositiveButton(android.R.string.ok, this)
                    .create();
        }

        /**
         * Implementation method of interface DialogInterface.OnClickListener.
         * Triggered when a dialog button is pressed.
         *
         * @param dialog The button in which dialog box is pressed.
         * @param which  Which button is pressed, e.g.
         *               DialogInterface.BUTTON_POSITIVE
         */
        @Override
        public void onClick(DialogInterface dialog, int which) {
            dismiss();
            requireActivity().finish();
        }
    }
}

// E.O.F
