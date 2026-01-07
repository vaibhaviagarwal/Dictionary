/*Vaibhavi Agarwal
Program Title: Spell Checker
Program Description: This program constructs a dictionary that allows users to insert, delete, and search for words.
Users can also shuffle, sort, or reset the dictionary. Additionally, users can upload text files to add words to the dictionary
and perform a spell check, which compares the text file against the dictionary to identify misspelled words. During the spell check
users are provided with options to add, ignore, or cancel the spell check. After each action, the status label updates describing
 the user's actions and provide feedback.
 */

import hsa_ufa3.*;

import java.util.Arrays;
import java.io.FileNotFoundException;
import java.util.*;

public class Dictionary {
    //initializes static variables, console, and GUI
    ArrayList<String> dictionary;
    Console c;
    DictionaryGUI gui;

    //the method that constructs the console, imports the guid, and initializes the arraylist
    public Dictionary(DictionaryGUI gui, Console c) {
        this.gui = gui;
        dictionary = new ArrayList<String>();
        this.c = c;
    }

    /// /////////////////////////////////// DO NOT MODIFY ... DO NOT TOUCH ABOVE ////////////////////////////////////////

    //Gets user input and adds the word as long as it is alphanumeric, has a minimum length of 1, and isn't already in the dictionary
    //Stores word in lowercase
    //If added, returns true and updates the status, else returns false
    public boolean insert(String word) {
        word = word.toLowerCase();
        if (!dictionary.contains(word)) {
            dictionary.add(word);
            Collections.sort(dictionary);
            updateStatusLabel("Word was inserted");
            return true;
        } else {
            return false;
        }
    }

    //Gets user input and removes it from the dictionary as long as it exists
    //Returns true if removed, and then updates the status
    //Returns false if word does not exist
    public boolean delete(String word) {
        word = word.toLowerCase();
        if (dictionary.contains(word)) {
            dictionary.remove(word);
            updateStatusLabel("Word was deleted");
            return true;
        } else {
            return false;
        }
    }

    //Gets user input and searches for the word within the dictionary
    //Returns false true if found, and false if not found
    public boolean search(String word) {
        return dictionary.contains(word);
    }

    //Returns the number of elements within the dictionary (counts the size)
    public int count() {
        return dictionary.size();
    }

    //Returns true if the dictionary is empty(has no contents), and false if not empty
    public boolean isEmpty() {
        return dictionary.isEmpty();
    }

    //Shuffles the elements in the dictionary randomly and updates the status
    public void shuffle() {
        Collections.shuffle(dictionary);
        updateStatusLabel("Dictionary has been shuffled");
    }

    //Sorts the elements in the dictionary in natural order and updates the status
    public void sort() {
        Collections.sort(dictionary);
        updateStatusLabel("Dictionary has been sorted");
    }

    //Removes all words from the dictionary and updates the status
    public void reset() {
        dictionary.removeAll(dictionary);
        updateStatusLabel("Dictionary has been reset");
    }

    //Displays each word in the dictionary on a new line
    public String getDictionaryToString() {
        String dicList = "";
        for (int i = 0; i < dictionary.size(); i++) {
            dicList += dictionary.get(i) + "\n";
        }
        return dicList;
    }

    // This method compares each word in the imported text file against the dictionary
    //If word is not found in the dictionary, it allows the user to add, ignore, or cancel spell check
    //If user chooses an invalid option it prompts the user with the options until they pick an acceptable one
    public void spellCheck(String fileName) {
        Scanner dataScan = null;
        boolean found = true;
        int optionPicked=0;

        try {
            dataScan = new Scanner(c.text.load(fileName));
            dataScan.useDelimiter("[^a-zA-Z0-9]");

        } catch (FileNotFoundException exception) {
            showErrorMessageDialog("File with the name " + fileName + " is not found");
            found = false;
        }

        if (found) {
            while (dataScan.hasNext()) {
                String word = dataScan.next();
                word = word.toLowerCase();

                if (word.isEmpty())
                    continue;
                if (!dictionary.contains(word)) {
                    do {
                        optionPicked = showWordNotFoundOptionDialog(word);
                        if (optionPicked == 0) {
                            insert(word);
                            updateStatusLabel("Word was inserted");
                        } else if (optionPicked == 1) {
                            updateStatusLabel("Word was ignored");
                        } else if (optionPicked == 2) {
                            updateStatusLabel("Spell Checker Cancelled");
                            break;
                        } else {
                            updateStatusLabel("Invalid Option Chosen");
                        }
                    } while (optionPicked > 2);
                    if (optionPicked==2){
                        break;
                    }
                }
            }
        }
        if (optionPicked!=2) {
            updateStatusLabel("Spell Check Completed");
        }
        else{
            updateStatusLabel("Spell Checker Cancelled");
        }
    }


    /// /////////////////////////////////// DO NOT MODIFY... DO NOT TOUCH BELOW  ////////////////////////////////////////
// adds the words in the file fileName to the dictionary arraylist
// and invokes the updateStatusLabel with a appropriate message in order to
// update the dictionary text area of the window
    public void addWordsToDictionary(String fileName) {
        Scanner dataScan = null;
        boolean found = true;

        // try to load the file with named fileName
        try {
            //inputData is just a text file
            dataScan = new Scanner(c.text.load(fileName));

            // set the word separator to be all non alphanumeric characters
            dataScan.useDelimiter("[^a-zA-Z0-9]");

        } catch (FileNotFoundException exception) {
            showErrorMessageDialog("File with the name " + fileName + " is not found");
            found = false;
        }
        // will run as long as file exists and the exception did not run
        if (found) {
            // Checks to see if there are more tokens read
            while (dataScan.hasNext()) {
                // get the next word and pass the word to the insert method
                String word = dataScan.next();
                insert(word);
            }
        }
        // update the status label so the dictionary text area can be updated
        updateStatusLabel("Dictionary words have been loaded");
    }

    // update the status label so the dictionary text area can be updated
    public void updateStatusLabel(String message) {
        gui.updateStatusLabel(message);
    }

    // creates the popup with options on what to do when the word is not found
    public int showWordNotFoundOptionDialog(String word) {
        return gui.showWordNotFoundOptionDialog(word);
    }

    // creates a popup indicating there is an error with the last action
    public void showErrorMessageDialog(String message) {
        Message.showMessageDialog(message, "ERROR", c, Message.ERROR, true);
    }

    public static void main(String[] args) {
        DictionaryGUI temp = new DictionaryGUI();
        temp.run();
    }
}

