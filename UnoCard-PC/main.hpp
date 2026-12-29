////////////////////////////////////////////////////////////////////////////////
//
// Uno Card Game 4 PC
// Author: Hikari Toyama
// Compile Environment: Qt 5 with Qt Creator
// COPYRIGHT HIKARI TOYAMA, 1992-2027. ALL RIGHTS RESERVED.
//
////////////////////////////////////////////////////////////////////////////////

#ifndef __MAIN_HPP_494649FDFA62B3C015120BCB9BE17613__
#define __MAIN_HPP_494649FDFA62B3C015120BCB9BE17613__

#include <QImage>
#include <QWidget>
#include "Color.hpp"

typedef const char* String;

/**
 * Ui Namespace.
 */
namespace Ui {
class Main;
}

/**
 * AnimateLayer Class.
 */
class AnimateLayer {
public:
    QImage elem;
    int x1, y1, x2, y2;
};

/**
 * Game UI.
 */
class Main : public QWidget {
    Q_OBJECT

public:
    Main(int argc, char* argv[], QWidget* parent = nullptr);
    void refreshScreen(String message, int area = 0xff);
    void animate(int layerCount, AnimateLayer layer[]);
    void putText(String text, int x, int y);
    int play(int index, Color color = NONE);
    int draw(int count, bool force = false);
    int measureTextWidth(String text);
    void threadWait(int millis);
    void setStatus(int status);
    int swapWith(int whom);
    int onChallenge();
    int requestAI();
    int cycle();
    ~Main();

protected:
    void mousePressEvent(QMouseEvent* event);
    void paintEvent(QPaintEvent* event);
    void closeEvent(QCloseEvent* event);

private:
    Ui::Main* ui;
};

#endif // __MAIN_HPP_494649FDFA62B3C015120BCB9BE17613__

// E.O.F
