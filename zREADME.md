# CS-Class-Project
We created a chess simulator, with alternate gamemodes and a chess bot that plays against you at various 
levels of skill. This project included all of the required topics. Class inheritance is seen with each of the individual
types of pieces inheriting from the Piece class. Abstract classes are seen with the abstract Piece class that the other chess pieces inherit from. An interface can be seen with the PieceMovement
interface. Inner classes are present throughout the project; one such example is the BoardState class within the ChessBoard class. Method
overloading is highly frequently used, with just one example being the overloading of the isCheck() method to account for checking on both an actual and simulated board. Method overriding
is also frequently used; one example is each class that inherits from piece overriding the copyPiece() method. ArrayLists were frequently used; one example would be in moveViableHash() in the Piece class,
where an ArrayList that was stored as the value of the Hash Map is used to store a set of moves to check together to see if they are legal. A stack is used to undo and redo moves in the ChessBoard class. A HashMap 
is used to link an ArrayList<MovePair> to just one MovePair, especially useful in the case of castling which requires a move of both the King and the Rook. A graph is used for the undo/redo system in the context of each move node storing its history. A generic type is used ????.
An iterator is used to iterate over the squares of the chess board. A lambda expression is used to set the bheavior of the tile upon being pressed. A GUI is created by JFrame that visualizes the board. Event-driven programming
is seen by the fact that code is triggered when the tiles of the chess board are clicked. The JUnit testing suite is present. In order to play the game, select any combination of gamemodes, be it fog of war, chess960, or both,
and then select a difficulty of opponent. To play a move, first select a tile with a piece, then choose where you wish it to go. You may undo and redo moves using the buttons at the bottom. *Challenges section here*. In terms of distribution of work,
Daniel created most of the code that defines piece movement, including the movement function, the functions that return the locations pieces can move, and the simulated board that makes sure that of the locations pieces can usually go to,
only legal moves are selectable. *etc.* AI was not used in the creation of this project. In terms of external references, JFrame and Java documentation was used. Happy Chess!
*Don't forget to add generic types and the contribution of Lev and Noah*