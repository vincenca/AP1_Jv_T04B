package ru.vincenca.tictactoe.domain.model;

/*
 Состояние текущей игры.

 WAITING_FOR_PLAYERS  — игра создана и ожидает присоединения второго игрока
 TURN_OF_PLAYER       — игра активна
 DRAW                 — ничья (поле заполнено, победителя нет)
 WIN_OF_PLAYER        — игра завершена победой
*/

public enum GameStatus {
    WAITING_FOR_PLAYERS,
    TURN_OF_PLAYER,
    DRAW,
    WIN_OF_PLAYER
}
