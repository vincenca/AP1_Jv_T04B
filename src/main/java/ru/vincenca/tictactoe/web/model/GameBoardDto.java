package ru.vincenca.tictactoe.web.model;

import java.util.ArrayList;
import java.util.List;

public class GameBoardDto {

    private List<List<Integer>> cells;

    public GameBoardDto() {
        this.cells = new ArrayList<>();
    }

    public GameBoardDto(List<List<Integer>> cells) {
        this.cells = cells;
    }

    public List<List<Integer>> getCells() {
        return cells;
    }

    public void setCells(List<List<Integer>> cells) {
        this.cells = cells;
    }
}
