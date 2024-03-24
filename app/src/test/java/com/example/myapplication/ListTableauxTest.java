package com.example.myapplication;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.mockito.Mockito.*;

import android.app.Activity;

import com.example.myapplication.models.User;
import com.example.myapplication.tools.ApiConnector;
import com.example.myapplication.tools.BackgroundTask;
import com.example.myapplication.tools.Constants;
import com.google.gson.JsonObject;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {Config.OLDEST_SDK})
public class ListTableauxTest {

    private ListTableaux listTableauxActivity;
    private BackgroundTask backgroundTask;

    @Before
    public void setup() {
        // Crée une instance de l'activité
        listTableauxActivity = Robolectric.setupActivity(ListTableaux.class);
        // Mock BackgroundTask
        //backgroundTask = Mockito.mock(BackgroundTask.class);
    }

    @Test
    public void createBoard_ShouldAddNewBoard() {
        // Arrange
        // String boardName = "New Board";

        // Vous pouvez mocker ici le comportement attendu de vos appels réseau
        // et l'ajout du tableau à votre liste, puis vérifier si la liste contient bien le nouveau tableau.

        // Act
        // listTableauxActivity.create_board(boardName);

        listTableauxActivity.unit_test();

        // Assert
        // Ici, vous vérifierez si le nouveau tableau a bien été ajouté.
        // Cela peut dépendre de la manière dont votre méthode `create_board` est implémentée
        // et pourrait nécessiter de mocker la réponse de l'API et de vérifier l'état de la liste de tableaux après l'appel.
    }

    // Ajoutez d'autres tests unitaires selon le même modèle
}
