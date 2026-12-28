package com.threewise.chess;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;

public class MainActivity extends AppCompatActivity {

    static final int PAWN=1, KNIGHT=2, BISHOP=3, ROOK=4, QUEEN=5, KING=6;
    int turn=0; // 0=White, 1=Red, 2=Blue
    int selRow=-1, selCol=-1;
    int[][] pieceType = new int[8][8];
    int[][] ply = new int[8][8]; // 0,1,2 or 0=empty

    GridLayout boardGrid;
    TextView turnText;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        boardGrid = findViewById(R.id.board);
        turnText = findViewById(R.id.txtTurn);
        findViewById(R.id.btnNewGame).setOnClickListener(v -> newGame());
        newGame();
    }

    private void newGame() {
        // Reset
        for(int r=0;r<8;r++) Arrays.fill(pieceType[r],0);
        for(int r=0;r<8;r++) Arrays.fill(ply[r],0);

        // White back rank row 0
        pieceType[0][0]=ROOK; ply[0][0]=0; pieceType[0][1]=KNIGHT; ply[0][1]=0;
        pieceType[0][2]=BISHOP; ply[0][2]=0; pieceType[0][3]=QUEEN; ply[0][3]=0;
        pieceType[0][4]=KING; ply[0][4]=0; pieceType[0][5]=BISHOP; ply[0][5]=0;
        pieceType[0][6]=KNIGHT; ply[0][6]=0; pieceType[0][7]=ROOK; ply[0][7]=0;
        for(int c=0;c<8;c++) { pieceType[1][c]=PAWN; ply[1][c]=0; }

        // Red back rank row 7
        pieceType[7][0]=ROOK; ply[7][0]=1; pieceType[7][1]=KNIGHT; ply[7][1]=1;
        pieceType[7][2]=BISHOP; ply[7][2]=1; pieceType[7][3]=QUEEN; ply[7][3]=1;
        pieceType[7][4]=KING; ply[7][4]=1; pieceType[7][5]=BISHOP; ply[7][5]=1;
        pieceType[7][6]=KNIGHT; ply[7][6]=1; pieceType[7][7]=ROOK; ply[7][7]=1;
        for(int c=0;c<8;c++) { pieceType[6][c]=PAWN; ply[6][c]=1; }

        // Blue pieces distributed: some pawns on row 2, some pieces on row 2 as well but shifted conceptually
        // For demo: place blue king on e2, some pawns
        pieceType[2][4]=KING; ply[2][4]=2;
        for(int c=0;c<8;c++) { if(c!=4) { pieceType[2][c]=PAWN; ply[2][c]=2; } }

        updateTurnDisplay();
        updateBoard();
    }

    private void updateTurnDisplay() {
        String[] n={"White","Red","Blue"};
        turnText.setText("Player: "+n[turn]+"'s turn");
    }

    private void updateBoard() {
        boardGrid.removeAllViews();
        for(int r=0;r<8;r++) {
            for(int c=0;c<8;c++) {
                final int row=r, col=c;
                boardGrid.addView(makeSquare(r, c), new GridLayout.LayoutParams());
            }
        }
    }

    private android.view.View makeSquare(final int r, final int c) {
        android.widget.TextView tv = new android.widget.TextView(this);
        android.widget.GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0; lp.height = 0;
        lp.columnWeight = 1; lp.rowWeight = 1;
        tv.setLayoutParams(lp);
        tv.setGravity(android.view.Gravity.CENTER);
        tv.setTextSize(28f);

        boolean dark = (r+c)%2==0;
        tv.setBackgroundColor(dark ? getResources().getColor(R.color.board_dark) : getResources().getColor(R.color.board_light));

        int p = pieceType[r][c];
        int pl = ply[r][c];
        if(p==0) {
            tv.setText("");
        } else {
            char ch;
            switch(p) {
                case PAWN: ch='♙'; break;
                case KNIGHT: ch='♘'; break;
                case BISHOP: ch='♗'; break;
                case ROOK: ch='♖'; break;
                case QUEEN: ch='♕'; break;
                case KING: ch='♔'; break;
                default: ch='·';
            }
            tv.setText(String.valueOf(ch));
            if(pl==0) tv.setTextColor(Color.BLACK);
            else if(pl==1) tv.setTextColor(Color.RED);
            else if(pl==2) tv.setTextColor(Color.BLUE);
            else tv.setTextColor(Color.GRAY);
        }

        tv.setOnClickListener(v -> onSquare(r, c));
        return tv;
    }

    private void onSquare(int r, int c) {
        if(selRow<0) {
            if(pieceType[r][c]!=0 && ply[r][c]==turn) {
                selRow=r; selCol=c;
                Toast.makeText(this, "Selected: "+pieceType[r][c]+" at "+(char)('a'+c)+(8-r), Toast.LENGTH_SHORT).show();
                updateBoard();
            } else {
                Toast.makeText(this, "Not your piece!", Toast.LENGTH_SHORT).show();
            }
        } else {
            if(canMove(selRow, selCol, r, c)) {
                executeMove(selRow, selCol, r, c);
                turn = (turn+1)%3;
                updateTurnDisplay();
                selRow=-1; selCol=-1;
                updateBoard();
                if(kingCaptured()) {
                    Toast.makeText(this, "King captured! Next player's turn.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Invalid move!", Toast.LENGTH_SHORT).show();
            }
            selRow=-1; selCol=-1;
            updateBoard();
        }
    }

    // Check if destination square is valid target (empty or opponent)
    private boolean isValidTarget(int r2, int c2) {
        if(pieceType[r2][c2]==0) return true;
        return ply[r2][c2] != ply[selRow][selCol];
    }

    private boolean canMove(int r1, int c1, int r2, int c2) {
        if(r1<0||r1>7||c1<0||c1>7||r2<0||r2>7||c2<0||c2>7) return false;
        if(pieceType[r1][c1]==0) return false;
        if(ply[r1][c1]!=turn) return false;
        if(!isValidTarget(r2,c2)) return false;

        int piece = pieceType[r1][c1];
        int pr = ply[r1][c1];

        // Pawn moves
        if(piece==PAWN) {
            int forward = (pr==0)?-1:(pr==1?1:-1); // white up, red down, blue up (same as white for simplicity)
            // one step forward
            if(r2==r1+forward && c2==c1 && isValidTarget(r2,c2)) return true;
            // two step from starting row
            if((pr==0&&r1==6)||(pr==1&&r1==1)||(pr==2&&r1==2)) {
                if(r2==r1+forward*2 && c2==c1 && pieceType[r1+forward][c1]==0 && isValidTarget(r2,c2)) return true;
            }
            // capture diagonally
            if(Math.abs(r2-r1)==1 && Math.abs(c2-c1)==1 && isValidTarget(r2,c2)) return true;
            return false;
        }

        // Knight
        if(piece==KNIGHT) {
            int dr=Math.abs(r2-r1), dc=Math.abs(c2-c1);
            return ((dr==2&&dc==1)||(dr==1&&dc==2)) && isValidTarget(r2,c2);
        }

        // King
        if(piece==KING) {
            return Math.abs(r2-r1)<=1 && Math.abs(c2-c1)<=1 && isValidTarget(r2,c2);
        }

        // Rook
        if(piece==ROOK) {
            if(r1!=r2 && c1!=c2) return false;
            int stepR = (r2>r1)?1:-1, stepC = (c2>c1)?1:-1;
            int r=r1+stepR, c=c1+stepC;
            while(r!=r2 || c!=c2) {
                if(pieceType[r][c]!=0) return false;
                r+=stepR; c+=stepC;
            }
            return isValidTarget(r2,c2);
        }

        // Bishop
        if(piece==BISHOP) {
            if(Math.abs(r2-r1)!=Math.abs(c2-c1)) return false;
            int stepR = (r2>r1)?1:-1, stepC = (c2>c1)?1:-1;
            int r=r1+stepR, c=c1+stepC;
            while(r!=r2 || c!=c2) {
                if(pieceType[r][c]!=0) return false;
                r+=stepR; c+=stepC;
            }
            return isValidTarget(r2,c2);
        }

        // Queen = rook + bishop
        if(piece==QUEEN) {
            if(r1!=r2 && c1!=c2 && Math.abs(r2-r1)!=Math.abs(c2-c1)) return false;
            if(r1==r2 || c1==c2) {
                int stepR = (r2>r1)?1:-1, stepC = (c2>c1)?1:-1;
                int r=r1+stepR, c=c1+stepC;
                while(r!=r2 || c!=c2) {
                    if(pieceType[r][c]!=0) return false;
                    r+=stepR; c+=stepC;
                }
            } else {
                int stepR = (r2>r1)?1:-1, stepC = (c2>c1)?1:-1;
                int r=r1+stepR, c=c1+stepC;
                while(r!=r2 || c!=c2) {
                    if(pieceType[r][c]!=0) return false;
                    r+=stepR; c+=stepC;
                }
            }
            return isValidTarget(r2,c2);
        }

        return false;
    }

    private void executeMove(int r1, int c1, int r2, int c2) {
        pieceType[r2][c2] = pieceType[r1][c1];
        ply[r2][c2] = ply[r1][c1];
        pieceType[r1][c1] = 0;
        ply[r1][c1] = 0;

        // Pawn promotion
        if(pieceType[r2][c2]==PAWN && (r2==0||r2==7)) {
            pieceType[r2][c2] = QUEEN;
        }
    }

    private boolean kingCaptured() {
        for(int r=0;r<8;r++) for(int c=0;c<8;c++) {
            if(pieceType[r][c]==KING && ply[r][c]==0) return true;
            if(pieceType[r][c]==KING && ply[r][c]==1) return true;
            if(pieceType[r][c]==KING && ply[r][c]==2) return true;
        }
        return false;
    }
}
