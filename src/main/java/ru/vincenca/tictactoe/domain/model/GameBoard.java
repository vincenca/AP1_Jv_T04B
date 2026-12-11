package ru.vincenca.tictactoe.domain.model;

import java.util.Arrays;

/*
 Игровое поле крестиков-ноликов 3x3 в виде целочисленной матрицы.
 Значения ячеек: 0 — пусто, 1 — X (пользователь), 2 — O (компьютер).
*/

public class GameBoard {

    public static final int SIZE = 3; // размер игрового поля
    public static final int EMPTY = 0; // пустая ячейка на поле
    public static final int X = 1; // символ 'X' (крестик)
    public static final int O = 2; // символ 'O' (нолик)

    private final int[][] cells; // хранит состояние игрового поля

/*
 Конструктор по умолчанию.
 Инициализирует новое игровое поле размером SIZE x SIZE и
 заполняет пустыми ячейками (значение EMPTY).
*/

    public GameBoard() {
        this.cells = new int[SIZE][SIZE];
    }

/*
 Конструктор, принимающий существующее игровое поле.
 Используется для создания копии поля или для инициализации
 поля на основе предопределенной конфигурации.
*/

    public GameBoard(int[][] cells) {
        validateSize(cells);

        this.cells = new int[SIZE][SIZE];

        for (int i = 0; i < SIZE; i++) {
            this.cells[i] = Arrays.copyOf(cells[i], SIZE);
        }
    }

/*
 Проверка корректности размеров переданного поля
*/

    private static void validateSize(int[][] cells) {
        if (cells == null) {
            throw new IllegalArgumentException("cells must not be null");
        }

        if (cells.length != SIZE) {
            throw new IllegalArgumentException(
                "Board must have " + SIZE + " rows, got " + cells.length);
        }

        for (int i = 0; i < cells.length; i++) {
            if (cells[i] == null || cells[i].length != SIZE) {
                throw new IllegalArgumentException(
                    "Each row must have " + SIZE + " cells");
            }
        }
    }

/*
 Устанавливает значение для ячейки по указанным координатам (строка, столбец)
*/

    public void setCell(int row, int col, int value) {
        checkBounds(row, col);

        if (value != EMPTY && value != X && value != O) {
            throw new IllegalArgumentException(
                "Cell value must be EMPTY(0), X(1) or O(2), got " + value);
        }

        cells[row][col] = value;
    }

/*
 Возвращает копию текущего состояния игрового поля
*/

    public int[][] getCells() {
        int[][] copy = new int[SIZE][SIZE];

        for (int i = 0; i < SIZE; i++) {
            copy[i] = Arrays.copyOf(cells[i], SIZE);
        }

        return copy;
    }

/*
 Проверка, находятся ли указанные координаты (строка, столбец)
 в пределах допустимых границ игрового поля
*/

    private static void checkBounds(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            throw new IndexOutOfBoundsException(
                "Cell [" + row + "," + col + "] is out of bounds for " + SIZE + "x" + SIZE);
        }
    }
}
