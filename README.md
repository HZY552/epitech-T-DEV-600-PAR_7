## TRELLTECH

### -

### À propos du projet TRELLTECH

##### Avant de démarrer, assurez-vous que vous avez installé les éléments suivants sur votre projet :

- Android Studio
- MinSdk = 21
- TargetSdk = 34
- Androidx.appcompat:appcompat:1.6.1
- com.google.android.material:material:1.11.0
- com.squareup.okhttp3:okhttp:4.12.0
- com.squareup.retrofit2:converter-gson:2.9.0
- androidx.recyclerview:recyclerview:1.3.2
- androidx.test.runner.AndroidJUnitRunner

### API Method

#### 1.MethodGet

Cette méthode est une méthode générique pour effectuer des requêtes HTTP GET. Elle prend deux paramètres :

- url : Une chaîne de caractères représentant l'URL à laquelle envoyer la requête GET.

- classOfT : Une classe représentant le type de données vers lequel convertir le corps de la réponse.

```bash
public static <T> T MethodGet(String url, Class<T> classOfT) {
        try {
            Request request = new Request.Builder()
                    .get()
                    .url(url)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);

                assert response.body() != null;
                String responseBody = response.body().string();
                return gson.fromJson(responseBody, classOfT);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
```
#### 2.MethodPost

Cette méthode est une méthode générique pour effectuer des requêtes HTTP POST. Elle prend trois paramètres :

- url : Une chaîne de caractères représentant l'URL à laquelle envoyer la requête POST.
- payload : Un objet qui sera converti en chaîne JSON et utilisé comme corps de la requête POST.
- classOfT : Une classe représentant le type de données vers lequel convertir le corps de la réponse.

```bash
public static <T> T MethodPost(String url, Object payload, Class<T> classOfT) {

        String jsonPayload = gson.toJson(payload); // Convert the payload object to JSON string This allows you to pass any object that will be converted into a JSON string as the body of the POST request

        try {
            RequestBody body = RequestBody.create(jsonPayload, JSON);
            Request request = new Request.Builder()
                    .post(body)
                    .url(url)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new IOException("Unexpected code " + response.code() + ": " + response.message());
                }

                String responseBody = response.body().string();
                return gson.fromJson(responseBody, classOfT);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
```

#### 3.MethodUpdate

Cette méthode est une méthode générique pour effectuer des requêtes HTTP PUT, souvent utilisées pour mettre à jour des ressources sur un serveur. Elle prend deux paramètres :

- url : Une chaîne de caractères représentant l'URL à laquelle envoyer la requête PUT.
- classOfT : Une classe représentant le type de données vers lequel convertir le corps de la réponse.


```bash
public static <T> T update(String url, Class<T> classOfT) {

        RequestBody requestBody = RequestBody.create("", null);

        Request request = new Request.Builder()
                .put(requestBody)
                .url(url)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }

            if (response.body() == null) {
                throw new NullPointerException("Response body is null");
            }

            String responseBody = response.body().string();
            return gson.fromJson(responseBody, classOfT);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
```

#### 4.MethodUpdate

Cette méthode est une méthode générique pour effectuer des requêtes HTTP DELETE, utilisées pour supprimer des ressources sur un serveur. Elle prend deux paramètres :

- url : Une chaîne de caractères représentant l'URL à laquelle envoyer la requête DELETE.
- classOfT : Une classe représentant le type de données vers lequel convertir le corps de la réponse.


```bash
public static <T> T MethodDelete(String url, Class<T> classOfT) {
        try {
            Request request = new Request.Builder()
                    .delete()
                    .url(url)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new IOException("Unexpected code " + response);
                }

                if (response.body() == null) {
                    throw new NullPointerException("Response body is null");
                }

                String responseBody = response.body().string();
                return gson.fromJson(responseBody, classOfT);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
```

### BackgroundTask

La classe BackgroundTask est une classe abstraite qui permet d'exécuter des tâches en arrière-plan et de mettre à jour l'interface utilisateur sur le thread principal. Voici une explication de ses principaux éléments :

- private Activity activity; : C'est un champ privé de type Activity qui représente l'activité associée à la tâche en arrière-plan.

- public BackgroundTask(Activity activity) : C'est le constructeur de la classe. Il prend une instance de Activity en paramètre et l'assigne au champ activity.

- private void startBackground() : C'est une méthode privée qui lance un nouveau thread pour exécuter la tâche en arrière-plan. À l'intérieur de ce thread, la méthode doInBackground() est appelée pour effectuer la tâche, puis la méthode onPostExecute() est exécutée sur le thread principal à l'aide de activity.runOnUiThread().

- public void execute() : C'est une méthode publique qui lance l'exécution de la tâche en arrière-plan en appelant startBackground().

- public abstract void doInBackground(); : C'est une méthode abstraite qui doit être implémentée par les sous-classes de BackgroundTask. Elle contient le code à exécuter en arrière-plan.

- public abstract String onPostExecute(); : C'est une autre méthode abstraite qui doit être implémentée par les sous-classes de BackgroundTask. Elle est appelée après l'exécution de la tâche en arrière-plan et retourne une chaîne de caractères.

Cette classe fournit un cadre pour l'exécution de tâches en arrière-plan et la mise à jour de l'interface utilisateur après leur achèvement. Les sous-classes doivent étendre cette classe et implémenter les méthodes doInBackground() et onPostExecute() en fonction de leurs besoins spécifiques.

```bash
public abstract class BackgroundTask {

    private Activity activity;


    public BackgroundTask(Activity activity) {
        this.activity = activity;
    }

    private void startBackground() {
        new Thread(new Runnable() {
            public void run() {

                doInBackground();
                activity.runOnUiThread(new Runnable() {
                    public void run() {

                        onPostExecute();
                    }
                });
            }
        }).start();
    }
    public void execute(){
        startBackground();
    }

    public abstract void doInBackground();
    public abstract String onPostExecute();
}
```

### Exemple RecyclerView.Adapter
```bash
package com.example.myapplication.Adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.Tableaux;
import com.example.myapplication.models.Board;

import java.util.List;

public class AdapterTableaux extends RecyclerView.Adapter<AdapterTableaux.ViewHolder> {
    private List<Board> dataList;

    // Constructeur prenant une liste de tableaux
    public AdapterTableaux(List<Board> dataList) {
        this.dataList = dataList;
    }

    @NonNull
    @Override
    public AdapterTableaux.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Création de la vue pour chaque élément de la liste
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_tableaux, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdapterTableaux.ViewHolder holder, int position) {
        // Liaison des données à la vue
        Board board = dataList.get(position);
        holder.btn_tableaux.setText(board.getName());

        // Gestionnaire de clic sur le bouton de tableau
        holder.btn_tableaux.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Création de l'intention pour ouvrir l'activité Tableaux
                Intent intent = new Intent(v.getContext(), Tableaux.class);
                // Passage de l'identifiant du tableau sélectionné en tant qu'extra
                intent.putExtra("BOARD_ID", board.getId());
                // Démarrage de l'activité
                v.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        // Retourne le nombre d'éléments dans la liste
        return dataList.size();
    }

    // Classe interne ViewHolder pour maintenir les références des éléments de vue
    public static class ViewHolder extends RecyclerView.ViewHolder {
        Button btn_tableaux;

        // Constructeur prenant une vue comme paramètre
        public ViewHolder(View itemView) {
            super(itemView);
            // Initialisation du bouton à partir de la vue
            btn_tableaux = itemView.findViewById(R.id.btn_tableaux);
        }
    }
}

```

### Exemple Models
```bash
package com.example.myapplication.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Organizations implements Serializable {

    private String id;
    private String name;
    private String displayName;

    public Organizations(String id, String name, String displayName){
        this.id = id;
        this.name = name;
        this.displayName = displayName;
    }
    
    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getName() {
        return name;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public void setName(String name) {
        this.name = name;
    }
}

```