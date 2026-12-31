################################################################################
##
## Uno Card Game 4 PC
## Author: Hikari Toyama
## Compile Environment: Qt 5 with Qt Creator
## COPYRIGHT HIKARI TOYAMA, 1992-2027. ALL RIGHTS RESERVED.
##
################################################################################

TEMPLATE = app
CONFIG += c++17
CONFIG -= app_bundle
DESTDIR = $$PWD
INCLUDEPATH += $$PWD/include
RC_ICONS = resource/icon_128x128.ico
QT += core gui multimedia widgets
VERSION = 4.0.1.27011

HEADERS += \
    include/AI.hpp \
    include/Card.hpp \
    include/Color.hpp \
    include/Content.hpp \
    include/i18n.hpp \
    include/Player.hpp \
    include/SoundPool.hpp \
    include/Uno.hpp \
    main.hpp

SOURCES += \
    main.cpp

FORMS += \
    main.ui

# E.O.F
