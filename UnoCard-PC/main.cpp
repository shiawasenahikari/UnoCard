////////////////////////////////////////////////////////////////////////////////
//
// Uno Card Game 4 PC
// Author: Hikari Toyama
// Compile Environment: Qt 5 with Qt Creator
// COPYRIGHT HIKARI TOYAMA, 1992-2027. ALL RIGHTS RESERVED.
//
////////////////////////////////////////////////////////////////////////////////

#include <QPen>
#include <QUrl>
#include <QFile>
#include <QFont>
#include <QIcon>
#include <QPair>
#include <QRect>
#include "AI.hpp"
#include <QBrush>
#include <QColor>
#include <QImage>
#include <QTimer>
#include <cstdlib>
#include <cstring>
#include <QString>
#include <QWidget>
#include "Uno.hpp"
#include "Card.hpp"
#include "i18n.hpp"
#include "main.hpp"
#include <QPainter>
#include "Color.hpp"
#include <QFileInfo>
#include <QIODevice>
#include "ui_main.h"
#include "Player.hpp"
#include <QEventLoop>
#include "Content.hpp"
#include <QCloseEvent>
#include <QMouseEvent>
#include <QPaintEvent>
#include <QApplication>
#include <QMediaPlayer>
#include <QFontDatabase>
#include "SoundPool.hpp"
#include <QMediaPlaylist>

typedef const char* String;
#define FILE_HEADER "UNO@HikariToyama"

// Global variables
static int mDiff;
static Uno* mUno;
static bool mAuto;
static I18N* i18n;
static int mScore;
static int mSpeed;
static int mStatus;
static int mWinner;
static int mHideFlag;
static int mIdxChoice;
static QImage mScreen;
static bool mInSettings;
static QImage mBackup[4];
static QPainter* mPainter;
static SoundPool* mSoundPool;
static AnimateLayer mLayer[4];
static QPainter* mBkPainter[4];
static QMediaPlayer* mMediaPlay;
static QMediaPlaylist* mMediaList;

// Constants
static const int STAT_IDLE = 0x1111;
static const int STAT_WELCOME = 0x2222;
static const int STAT_NEW_GAME = 0x3333;
static const int STAT_GAME_OVER = 0x4444;
static const int STAT_WILD_COLOR = 0x5555;
static const int STAT_DOUBT_WILD4 = 0x6666;
static const int STAT_SEVEN_TARGET = 0x7777;
static const int STAT_ASK_KEEP_PLAY = 0x8888;
static const QBrush BRUSH_RED(QColor(0xFF, 0x55, 0x55));
static const QBrush BRUSH_BLUE(QColor(0x55, 0x55, 0xFF));
static const QBrush BRUSH_GREEN(QColor(0x55, 0xAA, 0x55));
static const QBrush BRUSH_YELLOW(QColor(0xFF, 0xAA, 0x11));

/**
 * Defines the entry point for the console application.
 */
int main(int argc, char* argv[]) {
    QApplication app(argc, argv);
    Main window(argc, argv);

    app.setWindowIcon(QIcon("resource/icon_128x128.ico"));
    window.show();
    return app.exec();
}

/**
 * Triggered when application starts.
 */
Main::Main(int argc, char* argv[], QWidget* parent) : QWidget(parent) {
    QFont font;
    QString bgmPath;
    char hdr[] = FILE_HEADER;
    int i, hash, dw[64] = { 0 };
    QFile reader("UnoCard.stat");

    // Preparations
    QFontDatabase::addApplicationFont("resource/noto.ttc");
    if (argc > 0 && strstr(argv[0], "zh_CN") != nullptr) {
        font.setFamily("Noto Sans Mono CJK SC");
        font.setPixelSize(34);
        i18n = new I18N_zh_CN;
    } else if (argc > 0 && strstr(argv[0], "ja_JP") != nullptr) {
        font.setFamily("Noto Sans Mono CJK JP");
        font.setPixelSize(34);
        i18n = new I18N_ja_JP;
    } else {
        font.setFamily("Noto Sans Mono CJK JP");
        font.setPixelSize(34);
        i18n = new I18N_en_US;
    }

    mScore = 0;
    mSpeed = 1;
    mUno = Uno::getInstance();
    mSoundPool = new SoundPool;
    mMediaPlay = new QMediaPlayer;
    mMediaList = new QMediaPlaylist;
    bgmPath = QFileInfo("resource/bgm.mp3").absoluteFilePath();
    mMediaList->addMedia(QUrl::fromLocalFile(bgmPath));
    mMediaList->setPlaybackMode(QMediaPlaylist::Loop);
    mMediaPlay->setPlaylist(mMediaList);
    mMediaPlay->setVolume(50);
    if (reader.open(QIODevice::ReadOnly)) {
        // Using statistics data in UnoCard.stat file.
        if (reader.size() == strlen(FILE_HEADER) + 64 * sizeof(int)) {
            reader.read(hdr, strlen(FILE_HEADER));
            reader.read((char*)dw, 64 * sizeof(int));
            for (i = hash = 0; i < 63; ++i) {
                hash = 31 * hash + dw[i];
            }

            if (strcmp(hdr, FILE_HEADER) == 0 && hash == dw[63]) {
                // File verification success
                mScore = std::clamp(dw[0], -999, 9999);
                mUno->setLevel(dw[1]);
                mUno->setGameMode(dw[2]);
                mUno->setStackRule(dw[3]);
                mUno->setInitialCards(dw[4]);
                mUno->setForcePlayRule(dw[5]);
                mSoundPool->setEnabled(dw[6] != 0);
                mMediaPlay->setVolume(dw[7]);
                mSpeed = std::clamp(dw[8], 1, 3);
            }
        }

        reader.close();
    }

    mAuto = false;
    mIdxChoice = -1;
    mHideFlag = 0x00;
    mInSettings = false;
    mWinner = Player::YOU;
    for (i = 0; i < 4; ++i) {
        mBackup[i] = QImage(1600, 900, QImage::Format_RGB888);
        mBkPainter[i] = new QPainter(&mBackup[i]);
    }

    mScreen = QImage(1600, 900, QImage::Format_RGB888);
    mPainter = new QPainter(&mScreen);
    mPainter->setPen(Qt::NoPen);
    mPainter->setFont(font);
    ui = new Ui::Main;
    ui->setupUi(this);
    mMediaPlay->play();
    setStatus(STAT_WELCOME);
}

/**
 * Let our UI wait the number of specified milliseconds.
 *
 * @param millis How many milliseconds to wait.
 */
void Main::threadWait(int millis) {
    static QEventLoop loop;

    QTimer::singleShot(millis / mSpeed, &loop, SLOT(quit()));
    loop.exec();
}

/**
 * Change the value of global variable [mStatus]
 * and do the following operations when necessary.
 *
 * @param status New status value.
 */
void Main::setStatus(int status) {
    do {
        switch (mStatus = status) {
        case STAT_WELCOME:
            if (mInSettings) {
                refreshScreen(i18n->info_ruleSettings());
            } else {
                refreshScreen(i18n->info_welcome());
            }
            break;

        case STAT_NEW_GAME:
            mStatus = STAT_IDLE;

            // If quit during game, lose 200 points
            mScore -= 200;
            mUno->start();
            mIdxChoice = -1;
            refreshScreen(i18n->info_ready());
            threadWait(2000);
            switch (mUno->getRecentInfo()[3].card->content) {
            case DRAW2:
                // If starting with a [+2], let dealer draw 2 cards.
                status = draw(2, /* force */ true);
                break;

            case SKIP:
                // If starting with a [skip], skip dealer's turn.
                refreshScreen(i18n->info_skipped(mUno->getNow()), 0x00);
                threadWait(1500);
                status = mUno->switchNow();
                break;

            case REV:
                // If starting with a [reverse], change the action
                // sequence to COUNTERCLOCKWISE.
                mUno->switchDirection();
                refreshScreen(i18n->info_dirChanged());
                threadWait(1500);
                status = mUno->getNow();
                break;

            default:
                // Otherwise, go to dealer's turn.
                status = mUno->getNow();
                break;
            }
            break;

        case Player::COM1:
        case Player::COM2:
        case Player::COM3:
            // AI player's turn
            status = requestAI();
            break;

        case Player::YOU:
            // Your turn, select a hand card to play, or draw a card
            if (mInSettings) {
                refreshScreen("");
            } else if (mAuto
                || mUno->legalCardsCount4NowPlayer() == 0
                || mUno->getHandOf(Player::YOU).size() == 1) {
                status = requestAI();
            } else if (mIdxChoice < 0) {
                int r = mUno->getStackRule();
                int c = mUno->getStackCount();

                refreshScreen(c == 0
                        ? i18n->info_yourTurn()
                        : i18n->info_yourTurn_stack(c, r));
            } else {
                auto& hand = mUno->getHandOf(Player::YOU);
                Card* card = hand[mIdxChoice];

                refreshScreen(mUno->isLegalToPlay(card)
                        ? i18n->info_clickAgainToPlay(card->name)
                        : i18n->info_cannotPlay(card->name));
            }
            break;

        case STAT_WILD_COLOR:
            // Need to specify the following legal color after played a
            // wild card. Draw color sectors in the center of screen
            refreshScreen(i18n->ask_color(), 0x21);
            break;

        case STAT_DOUBT_WILD4:
            if (mUno->getNext() == Player::YOU && !mAuto) {
                // Challenge or not is decided by you
                int now = mUno->getNow();
                int color = int(mUno->next2lastColor());

                refreshScreen(i18n->ask_challenge(now, color), 0x00);
            } else if (AI::needToChallenge()) {
                // Challenge or not is decided by AI
                status = onChallenge();
            } else {
                mUno->switchNow();
                status = draw(4, /* force */ true);
            }
            break;

        case STAT_SEVEN_TARGET:
            // In 7-0 rule, when someone put down a seven card, the player
            // must swap hand cards with another player immediately.
            if (mAuto || mUno->getNow() != Player::YOU) {
                // Seven-card is played by AI. Select target automatically.
                status = swapWith(AI::calcBestSwapTarget4NowPlayer());
            } else {
                // Seven-card is played by you. Select target manually.
                refreshScreen(i18n->ask_target(), 0x00);
            }
            break;

        case STAT_ASK_KEEP_PLAY:
            // A legal card is drawn in your turn, ask to play it or not
            if (mAuto) {
                status = play(mIdxChoice, AI::calcBestColor4NowPlayer());
            } else {
                refreshScreen(i18n->ask_keep_play(), 0x01);
            }
            break;

        case STAT_GAME_OVER:
            if (mInSettings) {
                refreshScreen(i18n->info_ruleSettings());
            } else {
                refreshScreen(i18n->info_gameOver(mScore, mDiff));
            }
            break;

        default:
            break;
        }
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
int Main::measureTextWidth(String text) {
    int width = 0;
    QString txt(text);

    for (int i = 0, n = txt.length(); i < n; ++i) {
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
void Main::putText(String text, int x, int y) {
    QString txt(text);
    static const QPen pen_red(QColor(0xff, 0x77, 0x77));
    static const QPen pen_blue(QColor(0x77, 0x77, 0xff));
    static const QPen pen_green(QColor(0x77, 0xcc, 0x77));
    static const QPen pen_white(QColor(0xcc, 0xcc, 0xcc));
    static const QPen pen_yellow(QColor(0xff, 0xcc, 0x11));

    mPainter->setPen(pen_white);
    for (int i = 0, n = txt.length(); i < n; ++i) {
        if ('[' == txt[i] && i + 2 < n && txt[i + 2] == ']') {
            ++i;
            if (txt[i] == 'R')
                mPainter->setPen(pen_red);
            if (txt[i] == 'B')
                mPainter->setPen(pen_blue);
            if (txt[i] == 'G')
                mPainter->setPen(pen_green);
            if (txt[i] == 'W')
                mPainter->setPen(pen_white);
            if (txt[i] == 'Y')
                mPainter->setPen(pen_yellow);
            ++i;
        } else {
            mPainter->drawText(x, y, txt.mid(i, 1));
            x += ' ' <= txt[i] && txt[i] <= '~' ? 17 : 33;
        }
    }

    mPainter->setPen(Qt::NoPen);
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
void Main::refreshScreen(String message, int area) {
    static bool active;
    static String info;
    static QImage image;
    static const RecentInfo* recent;
    static int i, x, remain, size, status, used, width;

    // Lock the value of global variable [mStatus]
    status = mStatus;

    // Clear
    if ((area &= 0xff) == 0xff) {
        mPainter->drawImage(0, 0, mUno->getBackground());
    } else {
        image = mUno->getBackground();
        mPainter->drawImage(200, 584, image, 200, 584, 1200, 48);
    }

    // Message area
    width = measureTextWidth(message);
    putText(message, 800 - width / 2, 620);

    // Left-bottom & Right-bottom corner
    if ((area & 0x20) != 0x00) {
        if (area != 0xff) {
            image = mUno->getBackground();
            mPainter->drawImage(20, 844, image, 20, 844, 170, 48);
            mPainter->drawImage(1427, 844, image, 1427, 844, 153, 48);
        }

        // Left-bottom corner: <SETTINGS> button
        // Shows only when game is not in process
        if (status == Player::YOU
            || status == STAT_WELCOME
            || status == STAT_GAME_OVER) {
            active = mInSettings;
            putText(i18n->btn_settings(active), 20, 880);
        }

        // Right-bottom corner: <AUTO>
        if (!mInSettings && status == Player::YOU && !mAuto) {
            width = measureTextWidth(i18n->btn_auto());
            putText(i18n->btn_auto(), 1580 - width, 880);
        }
    }

    if (mInSettings) {
        // Show special screen when configuring game settings
        // BGM switch
        info = i18n->label_bgm();
        width = measureTextWidth(info);
        putText(info, 268 - width / 2, 60);
        image = mMediaPlay->volume() > 0
            ? mUno->findCard(GREEN, REV)->image
            : mUno->findCard(GREEN, REV)->darkImg;
        mPainter->drawImage(208, 80, image);

        // Sound effect switch
        info = i18n->label_snd();
        width = measureTextWidth(info);
        putText(info, 670 - width / 2, 60);
        image = mSoundPool->isEnabled()
            ? mUno->findCard(BLUE, REV)->image
            : mUno->findCard(BLUE, REV)->darkImg;
        mPainter->drawImage(610, 80, image);

        // Speed
        info = i18n->label_speed();
        width = measureTextWidth(info);
        putText(info, 1202 - width / 2, 60);
        image = mSpeed < 2
            ? mUno->findCard(RED, NUM1)->image
            : mUno->findCard(RED, NUM1)->darkImg;
        mPainter->drawImage(1012, 80, image);
        image = mSpeed == 2
            ? mUno->findCard(YELLOW, NUM2)->image
            : mUno->findCard(YELLOW, NUM2)->darkImg;
        mPainter->drawImage(1142, 80, image);
        image = mSpeed > 2
            ? mUno->findCard(GREEN, NUM3)->image
            : mUno->findCard(GREEN, NUM3)->darkImg;
        mPainter->drawImage(1272, 80, image);

        if (status != Player::YOU) {
            // [Level] option: easy / hard
            info = i18n->label_level(mUno->getLevel());
            width = measureTextWidth(info);
            putText(i18n->label_leftArrow(), 208, 690);
            putText(info, 456 - width / 2, 690);
            putText(i18n->label_rightArrow(), 638, 690);

            // Rule settings
            // Initial cards
            info = i18n->label_initialCards(mUno->getInitialCards());
            width = measureTextWidth(info);
            putText(i18n->label_leftArrow(), 896, 690);
            putText(info, 1144 - width / 2, 690);
            putText(i18n->label_rightArrow(), 1326, 690);

            // Game Mode
            info = i18n->label_gameMode(mUno->getGameMode());
            width = measureTextWidth(info);
            putText(i18n->label_leftArrow(), 208, 760);
            putText(info, 456 - width / 2, 760);
            putText(i18n->label_rightArrow(), 638, 760);

            // Stacking
            info = i18n->label_stackRule(mUno->getStackRule());
            width = measureTextWidth(info);
            putText(i18n->label_leftArrow(), 896, 760);
            putText(info, 1144 - width / 2, 760);
            putText(i18n->label_rightArrow(), 1326, 760);

            // Force play switch
            i = mUno->getForcePlayRule();
            putText(i18n->label_forcePlay(), 208, 830);
            putText(i18n->btn_keep(i == 0), 896, 830);
            putText(i18n->btn_ask(i == 1), 1110, 830);
            putText(i18n->btn_play(i == 2), 1290, 830);
        }
    } else if (status == STAT_WELCOME) {
        // For welcome screen, show the start button and your score
        image = mUno->getBackImage();
        mPainter->drawImage(740, 360, image);
        width = measureTextWidth(i18n->label_score());
        putText(i18n->label_score(), 500 - width, 800);
        image = mScore < 0
            ? mUno->getColoredWildImage(NONE)
            : mUno->findCard(RED, Content(mScore / 1000))->image;
        mPainter->drawImage(520, 700, image);
        i = qAbs(mScore / 100 % 10);
        image = mUno->findCard(BLUE, Content(i))->image;
        mPainter->drawImage(660, 700, image);
        i = qAbs(mScore / 10 % 10);
        image = mUno->findCard(GREEN, Content(i))->image;
        mPainter->drawImage(800, 700, image);
        i = qAbs(mScore % 10);
        image = mUno->findCard(YELLOW, Content(i))->image;
        mPainter->drawImage(940, 700, image);
    } else {
        // Center: card deck & recent played card
        if ((area & 0x40) != 0x00) {
            if (area != 0xff) {
                image = mUno->getBackground();
                mPainter->drawImage(270, 270, image, 270, 270, 271, 271);
            }

            image = mUno->getBackImage();
            mPainter->drawImage(338, 360, image);
        }

        if ((area & 0x80) != 0x00) {
            recent = mUno->getRecentInfo();
            for (i = 0, x = 986; i < 4; ++i, x += 44) {
                if (recent[i].card == nullptr) {
                    continue;
                } else if (recent[i].card->content == WILD) {
                    image = mUno->getColoredWildImage(recent[i].color);
                } else if (recent[i].card->content == WILD_DRAW4) {
                    image = mUno->getColoredWildDraw4Image(recent[i].color);
                } else {
                    image = recent[i].card->image;
                }

                mPainter->drawImage(x, 360, image);
            }
        }

        // Left-top corner: remain / used
        if (area != 0xff) {
            image = mUno->getBackground();
            mPainter->drawImage(20, 6, image, 20, 6, 170, 48);
        }

        remain = mUno->getDeckCount();
        used = mUno->getUsedCount();
        info = i18n->label_remain_used(remain, used);
        putText(info, 20, 42);

        // Right-top corner: weak color of each player
        if (area != 0xff) {
            image = mUno->getBackground();
            mPainter->drawImage(1427, 6, image, 1427, 6, 153, 48);
        }

        info = i18n->label_weak(
            mUno->getPlayer(Player::COM2)->getWeakColor(),
            mUno->getPlayer(Player::COM3)->getWeakColor(),
            mUno->getPlayer(Player::COM1)->getWeakColor(),
            mUno->getPlayer(Player::YOU)->getWeakColor());
        width = measureTextWidth(info);
        putText(info, 1580 - width, 42);

        // Left-center: Hand cards of Player West (COM1)
        if ((area & 0x02) != 0x00) {
            if (area != 0xff) {
                image = mUno->getBackground();
                mPainter->drawImage(20, 96, image, 20, 96, 165, 709);
            }

            if (status == STAT_GAME_OVER && mWinner == Player::COM1) {
                // Played all hand cards, it's winner
                width = measureTextWidth("WIN");
                putText("[G]WIN", 80 - width / 2, 461);
            } else if (((mHideFlag >> 1) & 0x01) == 0x00) {
                Player* p = mUno->getPlayer(Player::COM1);
                auto& h = p->getHand();

                size = int(h.size());
                width = 44 * qMin(size, 13) + 136;
                for (i = 0; i < size; ++i) {
                    image = p->isOpen(i) ? h[i]->image : mUno->getBackImage();
                    mPainter->drawImage(
                        /* x     */ 20 + i / 13 * 44,
                        /* y     */ 450 - width / 2 + i % 13 * 44,
                        /* image */ image);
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
                image = mUno->getBackground();
                mPainter->drawImage(190, 20, image, 190, 20, 1221, 181);
            }

            if (status == STAT_GAME_OVER && mWinner == Player::COM2) {
                // Played all hand cards, it's winner
                width = measureTextWidth("WIN");
                putText("[G]WIN", 800 - width / 2, 121);
            } else if (((mHideFlag >> 2) & 0x01) == 0x00) {
                Player* p = mUno->getPlayer(Player::COM2);
                auto& h = p->getHand();

                size = int(h.size());
                width = 44 * size + 76;
                for (i = 0; i < size; ++i) {
                    image = p->isOpen(i) ? h[i]->image : mUno->getBackImage();
                    mPainter->drawImage(800 - width / 2 + 44 * i, 20, image);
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
                image = mUno->getBackground();
                mPainter->drawImage(1416, 96, image, 1416, 96, 165, 709);
            }

            if (status == STAT_GAME_OVER && mWinner == Player::COM3) {
                // Played all hand cards, it's winner
                width = measureTextWidth("WIN");
                putText("[G]WIN", 1520 - width / 2, 461);
            } else if (((mHideFlag >> 3) & 0x01) == 0x00) {
                Player* p = mUno->getPlayer(Player::COM3);
                auto& h = p->getHand();

                size = int(h.size());
                width = 44 * qMin(size, 13) + 136;
                for (i = 13; i < size; ++i) {
                    image = p->isOpen(i) ? h[i]->image : mUno->getBackImage();
                    mPainter->drawImage(
                        /* x     */ 1416,
                        /* y     */ 450 - width / 2 + (i - 13) * 44,
                        /* image */ image);
                }

                for (i = 0; i < 13 && i < size; ++i) {
                    image = p->isOpen(i) ? h[i]->image : mUno->getBackImage();
                    mPainter->drawImage(
                        /* x     */ 1460,
                        /* y     */ 450 - width / 2 + i * 44,
                        /* image */ image);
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
                image = mUno->getBackground();
                mPainter->drawImage(190, 680, image, 190, 680, 1221, 201);
            }

            if (status == STAT_GAME_OVER && mWinner == Player::YOU) {
                // Played all hand cards, it's winner
                width = measureTextWidth("WIN");
                putText("[G]WIN", 800 - width / 2, 801);
            } else if ((mHideFlag & 0x01) == 0x00) {
                // Show your all hand cards
                auto& h = mUno->getHandOf(Player::YOU);

                size = int(h.size());
                width = 44 * size + 76;
                for (i = 0; i < size; ++i) {
                    if (status == STAT_GAME_OVER
                        || (status == Player::YOU && mUno->isLegalToPlay(h[i]))
                        || (status == STAT_ASK_KEEP_PLAY && i == mIdxChoice)) {
                        image = h[i]->image;
                    } else {
                        image = h[i]->darkImg;
                    }

                    mPainter->drawImage(
                        /* x     */ 800 - width / 2 + 44 * i,
                        /* y     */ i == mIdxChoice ? 680 : 700,
                        /* image */ image);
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
            // Draw blue sector
            mPainter->setBrush(BRUSH_BLUE);
            mPainter->drawPie(270, 270, 271, 271, 0, 90 * 16);

            // Draw green sector
            mPainter->setBrush(BRUSH_GREEN);
            mPainter->drawPie(270, 270, 271, 271, 0, -90 * 16);

            // Draw red sector
            mPainter->setBrush(BRUSH_RED);
            mPainter->drawPie(270, 270, 271, 271, 180 * 16, -90 * 16);

            // Draw yellow sector
            mPainter->setBrush(BRUSH_YELLOW);
            mPainter->drawPie(270, 270, 271, 271, 180 * 16, 90 * 16);
            break;

        case STAT_DOUBT_WILD4:
        case STAT_ASK_KEEP_PLAY:
            // Ask whether you want to challenge your previous player
            // Draw YES button
            mPainter->setBrush(BRUSH_GREEN);
            mPainter->drawPie(270, 270, 271, 271, 0, 180 * 16);
            width = measureTextWidth(i18n->label_yes());
            putText(i18n->label_yes(), 405 - width / 2, 358);

            // Draw NO button
            mPainter->setBrush(BRUSH_RED);
            mPainter->drawPie(270, 270, 271, 271, 0, -180 * 16);
            width = measureTextWidth(i18n->label_no());
            putText(i18n->label_no(), 405 - width / 2, 472);
            break;

        case STAT_SEVEN_TARGET:
            // Ask the target you want to swap hand cards with
            // Draw west sector (red)
            mPainter->setBrush(BRUSH_RED);
            mPainter->drawPie(270, 270, 271, 271, -90 * 16, -120 * 16);
            width = measureTextWidth("W");
            putText("W", 338 - width / 2, 440);

            // Draw east sector (green)
            mPainter->setBrush(BRUSH_GREEN);
            mPainter->drawPie(270, 270, 271, 271, -90 * 16, 120 * 16);
            width = measureTextWidth("E");
            putText("E", 472 - width / 2, 440);

            // Draw north sector (yellow)
            mPainter->setBrush(BRUSH_YELLOW);
            mPainter->drawPie(270, 270, 271, 271, 150 * 16, -120 * 16);
            width = measureTextWidth("N");
            putText("N", 405 - width / 2, 360);
            break;

        default:
            break;
        }
    }

    // Show screen
    update();
}

/**
 * Draw [mScreen] on the window. Called by system.
 */
void Main::paintEvent(QPaintEvent*) {
    static QPainter painter;
    static QRect roi(0, 0, 0, 0);

    roi.setWidth(this->width());
    roi.setHeight(this->height());
    painter.begin(this);
    painter.drawImage(roi, mScreen);
    painter.end();
}

/**
 * Triggered when a mouse press event occurred. Called by system.
 */
void Main::mousePressEvent(QMouseEvent* event) {
    if (event->button() == Qt::LeftButton) {
        // Only response to left-click events, and ignore the others
        int x = 1600 * event->x() / this->width();
        int y = 900 * event->y() / this->height();

        if (844 <= y && y <= 880 && 20 <= x && x <= 200) {
            // <SETTINGS> button
            if (mStatus == Player::YOU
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
                    mMediaPlay->setVolume(mMediaPlay->volume() > 0 ? 0 : 50);
                    setStatus(mStatus);
                } else if (610 <= x && x <= 730) {
                    // SND switch
                    mSoundPool->setEnabled(!mSoundPool->isEnabled());
                    setStatus(mStatus);
                    if (mSoundPool->isEnabled()) {
                        mSoundPool->play(SoundPool::SND_PLAY);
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
            } else if (654 <= y && y <= 690 && mStatus != Player::YOU) {
                if (208 <= x && x <= 273) {
                    // Level EASY
                    mUno->setLevel(Uno::LEVEL_EASY);
                    setStatus(mStatus);
                } else if (638 <= x && x <= 703) {
                    // Level HARD
                    mUno->setLevel(Uno::LEVEL_HARD);
                    setStatus(mStatus);
                } else if (896 <= x && x <= 961) {
                    // Decrease initial cards
                    mUno->decreaseInitialCards();
                    setStatus(mStatus);
                } else if (1326 <= x && x <= 1391) {
                    // Increase initial cards
                    mUno->increaseInitialCards();
                    setStatus(mStatus);
                }
            } else if (724 <= y && y <= 760 && mStatus != Player::YOU) {
                if (208 <= x && x <= 273) {
                    // Game mode, backward
                    mUno->setGameMode(mUno->getGameMode() - 1);
                    setStatus(mStatus);
                } else if (638 <= x && x <= 703) {
                    // Game mode, forward
                    mUno->setGameMode(mUno->getGameMode() + 1);
                    setStatus(mStatus);
                } else if (896 <= x && x <= 961) {
                    // Stacking, backward
                    mUno->setStackRule(mUno->getStackRule() - 1);
                    setStatus(mStatus);
                } else if (1326 <= x && x <= 1391) {
                    // Stacking, forward
                    mUno->setStackRule(mUno->getStackRule() + 1);
                    setStatus(mStatus);
                }
            } else if (794 <= y && y <= 830 && mStatus != Player::YOU) {
                if (896 <= x && x <= 997) {
                    // Force play, <KEEP> button
                    mUno->setForcePlayRule(0);
                    setStatus(mStatus);
                } else if (1110 <= x && x <= 1194) {
                    // Force play, <ASK> button
                    mUno->setForcePlayRule(1);
                    setStatus(mStatus);
                } else if (1290 <= x && x <= 1391) {
                    // Force play, <PLAY> button
                    mUno->setForcePlayRule(2);
                    setStatus(mStatus);
                }
            }
        } else if (844 <= y && y <= 880 && 1450 <= x && x <= 1580) {
            // <AUTO> button
            // In player's action, automatically play or draw cards by AI
            if (mStatus == Player::YOU && !mAuto) {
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

            case Player::YOU:
                if (mAuto) {
                    // Do operations automatically by AI strategies
                    break;
                } else if (700 <= y && y <= 880) {
                    auto& h = mUno->getHandOf(Player::YOU);
                    int size = int(h.size());
                    int width = 44 * size + 76;
                    int startX = 800 - width / 2;

                    if (startX <= x && x <= startX + width) {
                        // Hand card area
                        // Calculate which card clicked by the X-coordinate
                        int index = qMin((x - startX) / 44, size - 1);
                        Card* card = h[index];

                        // Try to play it
                        if (index != mIdxChoice) {
                            mIdxChoice = index;
                            setStatus(mStatus);
                        } else if (mUno->isLegalToPlay(card)) {
                            if (!card->isWild() || size < 2) {
                                setStatus(play(index, h[index]->color));
                            } else if (mUno->getStackRule() != 2
                                || card->content != WILD_DRAW4) {
                                setStatus(STAT_WILD_COLOR);
                            } else {
                                setStatus(play(index, mUno->lastColor()));
                            }
                        }
                    } else {
                        // Blank area, cancel your selection
                        mIdxChoice = -1;
                        setStatus(mStatus);
                    }
                } else if (360 <= y && y <= 540 && 338 <= x && x <= 458) {
                    // Card deck area, draw a card
                    setStatus(draw(1));
                }
                break;

            case STAT_WILD_COLOR:
                if (310 < y && y < 405) {
                    if (310 < x && x < 405) {
                        // Red sector
                        setStatus(play(mIdxChoice, RED));
                    } else if (405 < x && x < 500) {
                        // Blue sector
                        setStatus(play(mIdxChoice, BLUE));
                    }
                } else if (405 < y && y < 500) {
                    if (310 < x && x < 405) {
                        // Yellow sector
                        setStatus(play(mIdxChoice, YELLOW));
                    } else if (405 < x && x < 500) {
                        // Green sector
                        setStatus(play(mIdxChoice, GREEN));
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
                        mUno->switchNow();
                        setStatus(draw(4, /* force */ true));
                    }
                }
                break;

            case STAT_ASK_KEEP_PLAY:
                if (310 < x && x < 500 && 405 < y && y < 500) {
                    // No button, keep the drawn card
                    mIdxChoice = -1;
                    setStatus(STAT_IDLE);
                    refreshScreen(i18n->act_pass(Player::YOU));
                    threadWait(750);
                    setStatus(mUno->switchNow());
                } else if (310 < x && x < 500 && 310 < y && y < 405) {
                    // YES button, play the drawn card
                    auto& h = mUno->getHandOf(Player::YOU);
                    Card* card = h[mIdxChoice];

                    if (!card->isWild() || h.size() < 2) {
                        setStatus(play(mIdxChoice, card->color));
                    } else if (mUno->getStackRule() != 2
                        || card->content != WILD_DRAW4) {
                        setStatus(STAT_WILD_COLOR);
                    } else {
                        setStatus(play(mIdxChoice, mUno->lastColor()));
                    }
                } else if (700 <= y && y <= 880) {
                    auto& h = mUno->getHandOf(Player::YOU);
                    int size = int(h.size());
                    int width = 44 * size + 76;
                    int startX = 800 - width / 2;
                    Card* card = h[mIdxChoice];
                    int index = qMin((x - startX) / 44, size - 1);

                    if (!(startX <= x && x <= startX + width)
                        || index != mIdxChoice) {
                        break;
                    }

                    if (!card->isWild() || h.size() < 2) {
                        setStatus(play(mIdxChoice, card->color));
                    } else if (mUno->getStackRule() != 2
                        || card->content != WILD_DRAW4) {
                        setStatus(STAT_WILD_COLOR);
                    } else {
                        setStatus(play(mIdxChoice, mUno->lastColor()));
                    }
                }
                break;

            case STAT_SEVEN_TARGET:
                if (288 < y && y < 366) {
                    if (338 < x && x < 472) {
                        // North sector
                        setStatus(swapWith(Player::COM2));
                    }
                } else if (405 < y && y < 500) {
                    if (310 < x && x < 405) {
                        // West sector
                        setStatus(swapWith(Player::COM1));
                    } else if (405 < x && x < 500) {
                        // East sector
                        setStatus(swapWith(Player::COM3));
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
    }
}

/**
 * The unique AI entry point.
 *
 * @return Next status value.
 */
int Main::requestAI() {
    QPair<int, Color> ret;

    setStatus(STAT_IDLE);
    ret = mUno->getLevel() == Uno::LEVEL_EASY
        ? AI::easyAI_bestCardIndex4NowPlayer()
        : mUno->getGameMode() == Uno::MODE_NORMAL
        ? AI::hardAI_bestCardIndex4NowPlayer()
        : mUno->getGameMode() == Uno::MODE_2VS2
        ? AI::teamAI_bestCardIndex4NowPlayer()
        : AI::sevenZeroAI_bestCardIndex4NowPlayer();
    return ret.first >= 0 ? play(ret.first, ret.second) : draw(1);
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
int Main::draw(int count, bool force) {
    Card* card;
    String message;
    int i, index, now, size, width, flag;

    setStatus(STAT_IDLE);
    if (mUno->getStackCount() > 0) {
        count = mUno->getStackCount();
        force = true;
    }

    index = -1;
    card = nullptr;
    mIdxChoice = -1;
    now = mUno->getNow();
    flag = now == Player::YOU ? 0xff : 0x01 << now;
    for (i = 0; i < count; ++i) {
        index = mUno->draw(now, force);
        if (index < 0) {
            message = i18n->info_cannotDraw(now, Uno::MAX_HOLD_CARDS);
            refreshScreen(message, flag);
            break;
        }

        card = mUno->getHandOf(now)[index];
        size = int(mUno->getHandOf(now).size());
        mLayer[0].x1 = 338;
        mLayer[0].y1 = 360;
        switch (now) {
        case Player::COM1:
            width = 44 * qMin(size, 13) + 136;
            mLayer[0].elem = mUno->getBackImage();
            mLayer[0].x2 = 20 + index / 13 * 44;
            mLayer[0].y2 = 450 - width / 2 + index % 13 * 44;
            message = i18n->act_drawCardCount(now, count);
            break;

        case Player::COM2:
            width = 44 * size + 76;
            mLayer[0].elem = mUno->getBackImage();
            mLayer[0].x2 = 800 - width / 2 + 44 * index;
            mLayer[0].y2 = 20;
            message = i18n->act_drawCardCount(now, count);
            break;

        case Player::COM3:
            width = 44 * qMin(size, 13) + 136;
            mLayer[0].elem = mUno->getBackImage();
            mLayer[0].x2 = 1460 - index / 13 * 44;
            mLayer[0].y2 = 450 - width / 2 + index % 13 * 44;
            message = i18n->act_drawCardCount(now, count);
            break;

        default:
            width = 44 * size + 76;
            mLayer[0].elem = card->image;
            mLayer[0].x2 = 800 - width / 2 + 44 * index;
            mLayer[0].y2 = 700;
            message = i18n->act_drawCard(now, card->name);
            break;
        }

        mSoundPool->play(SoundPool::SND_DRAW);
        animate(1, mLayer);
        refreshScreen(message, flag);
        threadWait(300);
    }

    threadWait(750);
    if (count == 1
        && card != nullptr
        && mUno->getForcePlayRule() != 0
        && mUno->isLegalToPlay(card)) {
        // Player drew one card by themselves, the drawn card
        // can be played immediately if it's legal to play
        if (!card->isWild() && (mAuto || now != Player::YOU)) {
            now = play(index, card->color);
        } else if (card->isWild() && (mAuto || now != Player::YOU)) {
            now = play(index, AI::calcBestColor4NowPlayer());
        } else if (mUno->getForcePlayRule() == 1) {
            // Store index value as global value. This value
            // will be used after the wild color determined.
            mIdxChoice = index;
            now = STAT_ASK_KEEP_PLAY;
        } else if (!card->isWild()) {
            // Force play a non-wild card
            now = play(index, card->color);
        } else if (mUno->getStackRule() == 2
            && card->content == WILD_DRAW4) {
            // Force play a Wild +4 card, but do not change the next color
            now = play(index, mUno->lastColor());
        } else {
            // Force play a Wild / Wild +4 card, and change the next color
            mIdxChoice = index;
            now = STAT_WILD_COLOR;
        }
    } else {
        refreshScreen(i18n->act_pass(now), 0x00);
        threadWait(750);
        now = mUno->switchNow();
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
int Main::play(int index, Color color) {
    Card* card;
    int c, now, size, width, next, flag;

    setStatus(STAT_IDLE);
    now = mUno->getNow();
    size = int(mUno->getHandOf(now).size());
    if (mUno->getStackRule() == 2
        && mUno->getHandOf(now)[index]->content == WILD_DRAW4) {
        color = mUno->lastColor();
    }

    card = mUno->play(now, index, color);
    mIdxChoice = -1;
    mSoundPool->play(SoundPool::SND_PLAY);
    if (size == 2) {
        mSoundPool->play(SoundPool::SND_UNO);
    }

    if (card != nullptr) {
        mLayer[0].elem = card->image;
        switch (now) {
        case Player::COM1:
            width = 44 * qMin(size, 13) + 136;
            mLayer[0].x1 = 160 + index / 13 * 44;
            mLayer[0].y1 = 450 - width / 2 + index % 13 * 44;
            break;

        case Player::COM2:
            width = 44 * size + 76;
            mLayer[0].x1 = 800 - width / 2 + 44 * index;
            mLayer[0].y1 = 50;
            break;

        case Player::COM3:
            width = 44 * qMin(size, 13) + 136;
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
            if (mUno->getGameMode() == Uno::MODE_2VS2
                && (now == Player::YOU || now == Player::COM2)) {
                mDiff = mUno->getPlayer(Player::COM1)->getHandScore()
                    + mUno->getPlayer(Player::COM1)->getHandScore()
                    + mUno->getPlayer(Player::COM3)->getHandScore()
                    + mUno->getPlayer(Player::COM3)->getHandScore();
                mScore = qMin(9999, 200 + mScore + mDiff);
                mSoundPool->play(SoundPool::SND_WIN);
            } else if (mUno->getGameMode() == Uno::MODE_2VS2
                && (now == Player::COM1 || now == Player::COM3)) {
                mDiff = -mUno->getPlayer(Player::YOU)->getHandScore()
                    - mUno->getPlayer(Player::YOU)->getHandScore()
                    - mUno->getPlayer(Player::COM2)->getHandScore()
                    - mUno->getPlayer(Player::COM2)->getHandScore();
                mScore = qMax(-999, 200 + mScore + mDiff);
                mSoundPool->play(SoundPool::SND_LOSE);
            } else if (now == Player::YOU) {
                mDiff = mUno->getPlayer(Player::COM1)->getHandScore()
                    + mUno->getPlayer(Player::COM2)->getHandScore()
                    + mUno->getPlayer(Player::COM3)->getHandScore();
                mScore = qMin(9999, 200 + mScore + mDiff);
                mSoundPool->play(SoundPool::SND_WIN);
            } else {
                mDiff = -mUno->getPlayer(Player::YOU)->getHandScore();
                mScore = qMax(-999, 200 + mScore + mDiff);
                mSoundPool->play(SoundPool::SND_LOSE);
            }

            mAuto = false;
            mWinner = now;
            now = STAT_GAME_OVER;
        } else {
            // When the played card is an action card or a wild card,
            // do the necessary things according to the game rule
            flag = now == Player::YOU ? 0xe1 : (1 << now) | 0x80;
            switch (card->content) {
            case DRAW2:
                next = mUno->switchNow();
                if (mUno->getStackRule() != 0) {
                    c = mUno->getStackCount();
                    refreshScreen(i18n->act_playDraw2(now, next, c), flag);
                    threadWait(1500);
                    now = next;
                } else {
                    refreshScreen(i18n->act_playDraw2(now, next, 2), flag);
                    threadWait(1500);
                    now = draw(2, /* force */ true);
                }
                break;

            case SKIP:
                next = mUno->switchNow();
                refreshScreen(i18n->act_playSkip(now, next), flag);
                threadWait(1500);
                now = mUno->switchNow();
                break;

            case REV:
                mUno->switchDirection();
                refreshScreen(i18n->act_playRev(now));
                threadWait(1500);
                now = mUno->switchNow();
                break;

            case WILD:
                refreshScreen(i18n->act_playWild(now, color), flag);
                threadWait(1500);
                now = mUno->switchNow();
                break;

            case WILD_DRAW4:
                if (mUno->getStackRule() == 2) {
                    next = mUno->switchNow();
                    c = mUno->getStackCount();
                    refreshScreen(i18n->act_playDraw2(now, next, c), flag);
                    threadWait(1500);
                    now = next;
                } else {
                    next = mUno->getNext();
                    refreshScreen(i18n->act_playWildDraw4(now, next), flag);
                    threadWait(1500);
                    now = STAT_DOUBT_WILD4;
                }
                break;

            case NUM7:
                if (mUno->getGameMode() == Uno::MODE_7_0) {
                    refreshScreen(i18n->act_playCard(now, card->name), flag);
                    threadWait(750);
                    now = STAT_SEVEN_TARGET;
                    break;
                } // fallthrough

            case NUM0:
                if (mUno->getGameMode() == Uno::MODE_7_0) {
                    refreshScreen(i18n->act_playCard(now, card->name), flag);
                    threadWait(750);
                    now = cycle();
                    break;
                } // fallthrough

            default:
                refreshScreen(i18n->act_playCard(now, card->name), flag);
                threadWait(1500);
                now = mUno->switchNow();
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
int Main::onChallenge() {
    String info;
    int now, challenger;
    bool challengeSuccess;

    setStatus(STAT_IDLE);
    now = mUno->getNow();
    challenger = mUno->getNext();
    challengeSuccess = mUno->challenge(now);
    info = i18n->info_challenge(challenger, now, mUno->next2lastColor());
    refreshScreen(info, (1 << now) | 0x40);
    threadWait(1500);
    if (challengeSuccess) {
        // Challenge success, who played [wild +4] draws 4 cards
        refreshScreen(i18n->info_challengeSuccess(now), 0x00);
        threadWait(1500);
        now = draw(4, /* force */ true);
    } else {
        // Challenge failure, challenger draws 6 cards
        refreshScreen(i18n->info_challengeFailure(challenger), 0x00);
        threadWait(1500);
        mUno->switchNow();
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
int Main::swapWith(int whom) {
    static int x[] = { 740, 160, 740, 1320 };
    static int y[] = { 670, 360, 50, 360 };
    int curr, flag;

    setStatus(STAT_IDLE);
    curr = mUno->getNow();
    mHideFlag = (1 << curr) | (1 << whom);
    flag = (1 << curr) | (1 << whom) | (curr == Player::YOU ? 0x40 : 0x00);
    refreshScreen(i18n->info_7_swap(curr, whom), flag);
    mLayer[0].elem = mLayer[1].elem = mUno->getBackImage();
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
    mUno->swap(curr, whom);
    refreshScreen(i18n->info_7_swap(curr, whom), flag & ~0x40);
    threadWait(1500);
    return mUno->switchNow();
}

/**
 * In 7-0 rule, when a zero card is put down, everyone need to pass
 * the hand cards to the next player.
 *
 * @return Next status value.
 */
int Main::cycle() {
    static int x[] = { 740, 160, 740, 1320 };
    static int y[] = { 670, 360, 50, 360 };
    int curr, next, oppo, prev;

    setStatus(STAT_IDLE);
    mHideFlag = 0x0f;
    refreshScreen(i18n->info_0_rotate(), 0x0f);
    curr = mUno->getNow();
    next = mUno->getNext();
    oppo = mUno->getOppo();
    prev = mUno->getPrev();
    mLayer[0].elem = mUno->getBackImage();
    mLayer[0].x1 = x[curr];
    mLayer[0].y1 = y[curr];
    mLayer[0].x2 = x[next];
    mLayer[0].y2 = y[next];
    mLayer[1].elem = mUno->getBackImage();
    mLayer[1].x1 = x[next];
    mLayer[1].y1 = y[next];
    mLayer[1].x2 = x[oppo];
    mLayer[1].y2 = y[oppo];
    mLayer[2].elem = mUno->getBackImage();
    mLayer[2].x1 = x[oppo];
    mLayer[2].y1 = y[oppo];
    mLayer[2].x2 = x[prev];
    mLayer[2].y2 = y[prev];
    mLayer[3].elem = mUno->getBackImage();
    mLayer[3].x1 = x[prev];
    mLayer[3].y1 = y[prev];
    mLayer[3].x2 = x[curr];
    mLayer[3].y2 = y[curr];
    animate(4, mLayer);
    mHideFlag = 0x00;
    mUno->cycle();
    refreshScreen(i18n->info_0_rotate(), 0x0f);
    threadWait(1500);
    return mUno->switchNow();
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
void Main::animate(int layerCount, AnimateLayer layer[]) {
    int i, j;
    static QRect roi;

    for (i = 0; i < 10; ++i) {
        for (j = 0; j < layerCount; ++j) {
            roi.setX(layer[j].x1 + (layer[j].x2 - layer[j].x1) * i / 10);
            roi.setY(layer[j].y1 + (layer[j].y2 - layer[j].y1) * i / 10);
            roi.setWidth(layer[j].elem.width());
            roi.setHeight(layer[j].elem.height());
            mBkPainter[j]->drawImage(roi, mScreen, roi);
        }

        for (j = 0; j < layerCount; ++j) {
            mPainter->drawImage(
                /* x     */ layer[j].x1 + (layer[j].x2 - layer[j].x1) * i / 10,
                /* y     */ layer[j].y1 + (layer[j].y2 - layer[j].y1) * i / 10,
                /* image */ layer[j].elem);
        }

        update();
        threadWait(15);
        for (j = 0; j < layerCount; ++j) {
            roi.setX(layer[j].x1 + (layer[j].x2 - layer[j].x1) * i / 10);
            roi.setY(layer[j].y1 + (layer[j].y2 - layer[j].y1) * i / 10);
            roi.setWidth(layer[j].elem.width());
            roi.setHeight(layer[j].elem.height());
            mPainter->drawImage(roi, mBackup[j], roi);
        }
    }
}

/**
 * Triggered when application finishes.
 */
void Main::closeEvent(QCloseEvent*) {
    QFile writer("UnoCard.stat");

    if (writer.open(QIODevice::WriteOnly)) {
        // Store statistics data to file
        int dw[64] = {
            /* dw[0] = your score         */ qMax(-999, mScore),
            /* dw[1] = game level (ez/hd) */ mUno->getLevel(),
            /* dw[2] = game mode          */ mUno->getGameMode(),
            /* dw[3] = stacking switch    */ mUno->getStackRule(),
            /* dw[4] = initial cards      */ mUno->getInitialCards(),
            /* dw[5] = force play switch  */ mUno->getForcePlayRule(),
            /* dw[6] = snd switch         */ mSoundPool->isEnabled() ? 1 : 0,
            /* dw[7] = bgm switch         */ mMediaPlay->volume(),
            /* dw[8] = speed              */ mSpeed
        };

        // Fill unused bits with 1
        memset(dw + 9, -1, (63 - 9) * sizeof(int));

        // Calculate hash
        for (int i = 0; i < 63; ++i) {
            dw[63] = 31 * dw[63] + dw[i];
        }

        writer.write(FILE_HEADER, strlen(FILE_HEADER));
        writer.write((char*)dw, 64 * sizeof(int));
        writer.close();
    }

    exit(0);
}

/**
 * Triggered when application finishes.
 */
Main::~Main() {
    delete ui;
}

// E.O.F
