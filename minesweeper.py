import random

class Minesweeper:
    def __init__(self, rows, cols, mines):
        self.rows = rows
        self.cols = cols
        self.mines = mines
        self.board = self.create_board()
        self.place_mines()
        self.calculate_neighbors()
        self.revealed = [[False for _ in range(cols)] for _ in range(rows)]
        self.game_over = False

    def create_board(self):
        return [[0 for _ in range(self.cols)] for _ in range(self.rows)]

    def place_mines(self):
        mines_placed = 0
        while mines_placed < self.mines:
            row = random.randint(0, self.rows - 1)
            col = random.randint(0, self.cols - 1)
            if self.board[row][col] != '*':
                self.board[row][col] = '*'
                mines_placed += 1

    def calculate_neighbors(self):
        for row in range(self.rows):
            for col in range(self.cols):
                if self.board[row][col] != '*':
                    count = 0
                    for i in range(max(0, row - 1), min(self.rows, row + 2)):
                        for j in range(max(0, col - 1), min(self.cols, col + 2)):
                            if self.board[i][j] == '*':
                                count += 1
                    self.board[row][col] = count

    def reveal_cell(self, row, col):
        if self.game_over or self.revealed[row][col]:
            return

        self.revealed[row][col] = True

        if self.board[row][col] == '*':
            self.game_over = True
            return

        if self.board[row][col] == 0:
            for i in range(max(0, row - 1), min(self.rows, row + 2)):
                for j in range(max(0, col - 1), min(self.cols, col + 2)):
                    self.reveal_cell(i, j)

    def print_board(self):
        for row in range(self.rows):
            for col in range(self.cols):
                if self.revealed[row][col]:
                    print(self.board[row][col], end=" ")
                else:
                    print("#", end=" ")
            print()
