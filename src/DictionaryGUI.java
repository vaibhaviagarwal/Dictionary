//Credit: Donald Corea

import hsa_ufa3.*;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DictionaryGUI {

   static Dictionary list;
   static Console c;
   static JTextArea dictionaryTextArea;
   static JTextPane wordsInFileTextArea;
   static JButton addWordsBtn, searchBtn, insertBtn, delBtn, spellCheckLoadDocBtn, shuffleBtn, sortBtn, resetBtn, exitBtn;
   static JTextField addWordsField, searchField, insertField, delField, spellCheckField;
   static JLabel dictionarylbl, wordsInDocLbl, statusLbl, countLbl, isEmptylbl;
   static String[] placeholders;

   // constructor to initialize the console, components
   public DictionaryGUI() {
   
   
      c = new Console(800, 600, "My Dictonary");
      setupComponents();
   
      list = new Dictionary(this, c);
   
   }
   // starting point of the program
   public void run() {
   
      boolean result = false;
      String fieldText;
      String listOfWords;
   
      // loop until the x button is pressed on the top right of window
      while (true) {
         for (ConsoleEvent event : c.getEvents()) {
         
            // if it's a button event, the perform the appropriate action
            if (event != null && event.isType(ConsoleEvent.ACTIONEVENT)) {
            
               if (event.getSource() == sortBtn) {
                  list.sort();
               }
               else if (event.getSource() == shuffleBtn) {
                  list.shuffle();
               }
               else if (event.getSource() == resetBtn) {
                  list.reset();
               }
               else if (event.getSource() == exitBtn) {
                  c.close();
               }
               
               
               else if (event.getSource() == addWordsBtn || event.getSource() == addWordsField) {
                  // get the text in the field
                  fieldText = addWordsField.getText();
                  // check if it's the default text
                  if (fieldText.equals(placeholders[0])) {
                     Message.showMessageDialog("Invalid filename", "ERROR", c, Message.ERROR, false);
                  } else {
                     // perform the appropriate action
                     list.addWordsToDictionary(fieldText);
                     // get the words in the dictionary
                     listOfWords = list.toString();
                     // update the dictionary text area with the list of words
                     displayWords(dictionaryTextArea, listOfWords);
                  }
               
               } else if (event.getSource() == insertBtn || event.getSource() == insertField) {
                  fieldText = insertField.getText();
                  if (fieldText.equals(placeholders[1])) {
                     Message.showMessageDialog("Invalid word to insert", "ERROR", c, Message.ERROR, false);
                  } else {
                     result = list.insert(fieldText);
                  
                     if (result) {
                        // update the dictionary text area with the list of words
                        displayWords(dictionaryTextArea, list.toString());
                        // display success message
                        Message.showMessageDialog("\"" + fieldText + "\" was inserted", "SUCCESS", c, Message.INFO, false);
                     } else {
                        // display failed message
                        Message.showMessageDialog("\"" + fieldText + "\" was NOT inserted. Not a new word", "FAILED", c, Message.WARNING, false);
                     }
                  }
               } else if (event.getSource() == delBtn || event.getSource() == delField) {
                  fieldText = delField.getText();
                  if (fieldText.equals(placeholders[2])) {
                     Message.showMessageDialog("Invalid word to delete", "ERROR", c, Message.ERROR, false);
                  } else {
                     result = list.delete(fieldText);
                     if (result) {
                        // update the dictionary text area with the list of words
                        displayWords(dictionaryTextArea, list.toString());
                        // display success message
                        Message.showMessageDialog("\"" + fieldText + "\" was deleted", "SUCCESS", c, Message.INFO, false);
                     } else {
                        // display failed message
                        Message.showMessageDialog("\"" + fieldText + "\" was NOT deleted. Word not found", "FAILED", c, Message.WARNING, false);
                     }
                  
                  }
               } else if (event.getSource() == searchBtn || event.getSource() == searchField) {
                  fieldText = searchField.getText();
                  if (fieldText.equals(placeholders[3])) {
                     Message.showMessageDialog("Invalid word to search", "ERROR", c, Message.ERROR, false);
                  } else {
                     result = list.search(fieldText);
                  
                     if (result) {
                        // update the dictionary text area with the list of words
                        displayWords(dictionaryTextArea, list.toString());
                        // display success message
                        Message.showMessageDialog("\"" + fieldText + "\" was found", "SUCCESS", c, Message.INFO, false);
                     } else {
                        // display failed message
                        Message.showMessageDialog("\"" + fieldText + "\" was NOT found", "FAILED", c, Message.WARNING, false);
                     }
                  }
               } else if (event.getSource() == spellCheckLoadDocBtn || event.getSource() == spellCheckField) {
               
                  fieldText = spellCheckField.getText();
                  if (fieldText.equals(placeholders[0])) {
                     Message.showMessageDialog("Invalid filename", "ERROR", c, Message.ERROR, false);
                  
                  } else {
                     // open up the file and put the content to the document area
                     boolean success = loadWordsToTextPane(fieldText, wordsInFileTextArea);
                  
                     if (success) {
                        // perform spellcheck on this new file
                        list.spellCheck(fieldText);
                     }
                  }
               }
            }
         }
      
         countLbl.setText("# of Words: " + list.count());
         isEmptylbl.setText("Is Empty? " + list.isEmpty());

         c.clock(60);
      }
   
   }

   public static void setupComponents() {
      int xOffSet = 0;
      int yOffset = 50;
      placeholders = new String[]{"Enter filename", "Type the word to insert", "Type the word to delete", "Type the word to search for"};
   
      dictionarylbl = c.component.addJLabel("Words in Dictionary", 10, 25, 200, 40);
   
      dictionaryTextArea = c.component.addJTextArea(10 + xOffSet, 10 + yOffset, 200, 400);
      dictionaryTextArea.setEditable(false);
      wordsInDocLbl = c.component.addJLabel("Words in Document", 220 + xOffSet, 140 + yOffset, 600, 40);
   
   
      addWordsBtn = c.component.addJButton("Initialize Dictionary from File", 430 + xOffSet, 10 + yOffset, 200, 30);
      addWordsField = c.component.addJTextFieldWithPlaceholder(220 + xOffSet, 10 + yOffset, 200, 30, placeholders[0]);
   
      insertBtn = c.component.addJButton("Insert Word", 430 + xOffSet, 45 + yOffset, 200, 30);
      insertField = c.component.addJTextFieldWithPlaceholder(220 + xOffSet, 45 + yOffset, 200, 30, placeholders[1]);
   
      delBtn = c.component.addJButton("Delete Word", 430 + xOffSet, 80 + yOffset, 200, 30);
      delField = c.component.addJTextFieldWithPlaceholder(220 + xOffSet, 80 + yOffset, 200, 30, placeholders[2]);
   
      searchBtn = c.component.addJButton("Search for Word", 430 + xOffSet, 115 + yOffset, 200, 30);
      searchField = c.component.addJTextFieldWithPlaceholder(220 + xOffSet, 115 + yOffset, 200, 30, placeholders[3]);
   
   
      spellCheckLoadDocBtn = c.component.addJButton("Load Doc to Spellcheck", 430 + xOffSet, 380 + yOffset, 200, 30);
      spellCheckField = c.component.addJTextFieldWithPlaceholder(220 + xOffSet, 380 + yOffset, 200, 30, placeholders[0]);
   
      wordsInFileTextArea = c.component.addJTextPane(220 + xOffSet, 175 + yOffset, 565, 200);
      wordsInFileTextArea.setEditable(false);
   
      resetBtn = c.component.addJButton("Reset Dictionary", 635 + xOffSet, 380 + yOffset, 150, 30);
   
      exitBtn = c.component.addJButton("Exit Program", 635 + xOffSet, 415 + yOffset, 150, 30);
   
      statusLbl = c.component.addJLabel("Status: No action Performed", 10 + xOffSet, 450 + yOffset, 600, 40);
      countLbl = c.component.addJLabel("# of Words: 0", 10 + xOffSet, 410 + yOffset, 600, 40);
      isEmptylbl = c.component.addJLabel("Is Empty? True", 10 + xOffSet, 430 + yOffset, 600, 40);
      shuffleBtn = c.component.addJButton("Shuffle the Dictionary Words", 635 + xOffSet, 10 + yOffset, 150, 65);
      String text = "<html>Shuffle the <br> Dictionary Words</html>";
      shuffleBtn.setText(text);
   
      sortBtn = c.component.addJButton("Sort the Dictionary Words", 635 + xOffSet, 80 + yOffset, 150, 65);
      text = "<html>Sort the <br> Dictionary Words</html>";
      sortBtn.setText(text);
   
   
   
   }

   public static boolean loadWordsToTextPane(String fileName, JTextPane textPane) {
      Scanner dataScan = null;
      boolean found = true;
   
      try {
         //inputData is just a text file
         dataScan = new Scanner(c.text.load(fileName));
      
      } catch (FileNotFoundException exception) {
         Message.showMessageDialog("File with the name " + fileName + " is not found", "ERROR", c, Message.ERROR, true);
         found = false;
      }
   
      // will run as long as file exists and the exception did not run
      if (found) {
         String result = "";
         while (dataScan.hasNextLine()) {
            result = result + dataScan.nextLine().toLowerCase();
         }
         textPane.setText(result);
      }
      return found;
   }


   public static void displayWords(JTextArea myTextArea, String words) {
      myTextArea.setText(words);
   }

   public static void unHighlightWord(JTextPane textPane, String word) {
      StyledDocument doc = textPane.getStyledDocument();
      String text;
      try {
         text = doc.getText(0, doc.getLength()); // Get full text
      } catch (BadLocationException e) {
         e.printStackTrace();
         return;
      }
   
      int index = text.indexOf(word); // Find the word in the text
      while (index >= 0) {
         // Create a bold & underlined style
         Style style = textPane.addStyle("notBoldUnderlineLarger", null);
         StyleConstants.setBold(style, false);
      
         StyleConstants.setFontSize(style, 12);
      
         // Apply style to the found word
         doc.setCharacterAttributes(index, word.length(), style, false);
      
         // Look for next occurrence
         index = text.indexOf(word, index + word.length());
      }
   }

   public static void highlightWord(JTextPane textPane, String word) {
      StyledDocument doc = textPane.getStyledDocument();
      String text;
      try {
         text = doc.getText(0, doc.getLength()); // Get full text
      } catch (BadLocationException e) {
         e.printStackTrace();
         return;
      }
   
      Pattern pattern = Pattern.compile("(?<!\\w)" + Pattern.quote(word) + "(?!\\w)");
      Matcher matcher = pattern.matcher(text);
   
      ArrayList<Integer> indices = new ArrayList<>();
   
      // Find all occurrences of the full word
      while (matcher.find()) {
         indices.add(matcher.start());
      }
   
      // Create a bold, underlined, and larger style
      Style style = textPane.addStyle("BoldUnderlineLarge", null);
      StyleConstants.setBold(style, true);
      // StyleConstants.setUnderline(style, true);
      StyleConstants.setFontSize(style, 20); // Increase font size
   
      // Apply style to all matched words
      for (int index : indices) {
         doc.setCharacterAttributes(index, word.length(), style, false);
      }
   }

   public void updateStatusLabel(String message) {
      statusLbl.setText("Status: " + message);
      dictionaryTextArea.setText(list.toString());
      countLbl.setText("# of Words: " + list.count());
      isEmptylbl.setText("Is Empty? " + list.isEmpty());
   }

   public int showWordNotFoundOptionDialog(String word) {
      String[] options = {"Add to Dictionary", "Ignore the Word", "Cancel Spell Checker", "Some invalid input"};
      highlightWord(wordsInFileTextArea, word);
      int n = Message.showOptionDialog("\"" + word + "\"" + " was not found in dictionary", "Spell Checker", options, c, Message.QUESTION);
      unHighlightWord(wordsInFileTextArea, word);
   
      if (n <= 2) {
         return n;
      } else {
         return (int) (Math.random() * 999999999 + 2);
      }
   }

}