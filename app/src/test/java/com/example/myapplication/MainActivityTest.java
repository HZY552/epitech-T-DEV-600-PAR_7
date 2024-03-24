package com.example.myapplication;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

import com.example.myapplication.models.Organizations;
import com.example.myapplication.tools.ApiConnector;

public class MainActivityTest {

    private MainActivity mainActivity;
    private Organizations mockedOrganization;

    @Before
    public void setup() {
        mainActivity = Mockito.mock(MainActivity.class);
        // Mockez également les autres dépendances nécessaires.
        mockedOrganization = new Organizations("test","test","test");
        mockedOrganization.setId("mockedId");
        mockedOrganization.setDisplayName("mockedName");

        // Simuler le comportement de la méthode ApiConnector.MethodPost
        Mockito.when(ApiConnector.MethodPost(anyString(), any(), eq(Organizations.class)))
                .thenReturn(mockedOrganization);
    }

    @Test
    public void testCreateNewWorkspaces() {
        String workspaceName = "Test Workspace";

        // Exécuter la méthode à tester
        mainActivity.create_new_workspaces(workspaceName);

        // Vérifiez que la liste des organisations a été mise à jour avec la nouvelle organisation
        // Ceci est un exemple, la logique exacte de vérification dépendra de la mise en œuvre de votre méthode
        assert(mainActivity.getData_organisation().contains(mockedOrganization));
    }
}
