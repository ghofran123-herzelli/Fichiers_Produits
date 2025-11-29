package com.example.elayech.produits;

import androidx.appcompat.app.AppCompatActivity;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutionException;

public class SupprimerProduit extends AppCompatActivity {
    public String flux=""; Spinner spinner; TextView Etat; String codeProduit;
    private class ProductGetAllTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {

            String url = "http://192.168.30.22/androidphp/get_all_products.php";

            String serverResponse = "";
            try {
                URL urlObj = new URL(url);
                HttpURLConnection conn = (HttpURLConnection) urlObj.openConnection();
                InputStream inputStream = conn.getInputStream();
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = bufferedReader.readLine()) != null) {
                    response.append(line);
                }

                bufferedReader.close();
                inputStream.close();

                // Réponse du serveur
                serverResponse = response.toString();
                // Faire quelque chose avec la réponse si nécessaire
                // Etat.setText(serverResponse);


                conn.disconnect();
            } catch (IOException e) {
                e.printStackTrace();
                serverResponse = "erreur";
                serverResponse = "Erreur: " + e.getMessage(); // Afficher le message d'erreur réel
                //Etat.setText(serverResponse);
                // Gérer les erreurs ici
                //  Etat.setText("" + "erreur");
            }

            return serverResponse;
        }
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

        }
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_supprimer_produit);
        Etat=(TextView)findViewById(R.id.Etat);
        spinner = (Spinner) findViewById(R.id.spinner);
        ProductGetAllTask tache=new ProductGetAllTask();

        tache.execute();


        try{ flux=tache.get(); //Récupération de la réponse de la page web php déclenchée (url)
            //Etat.setText(flux);

            // Analyse de la réponse JSON

            JSONObject jsonResponse = new JSONObject(flux);
            JSONArray itemsArray = jsonResponse.getJSONArray("products");

            // Création de la liste d'objets Item

            // Etat.setText(Integer.toString(itemsArray.length()));
            Item itemList[] = new Item[itemsArray.length()];
            for (int i = 0; i < itemsArray.length(); i++) {
                JSONObject jsonItem = itemsArray.getJSONObject(i);

                int pid = Integer.parseInt(jsonItem.getString("pid"));
                String name = jsonItem.getString("name");
                double price = Double.parseDouble(jsonItem.getString("price"));
                String description = jsonItem.getString("description");

                // Création d'un objet Item et ajout à la liste
                itemList[i] = new Item(pid, name, description, price); // Utilisez votre constructeur

            }

            // Création d'un adaptateur  pour la ListView
            ArrayAdapter<Item> adapter = new ArrayAdapter<Item>(this, android.R.layout.simple_spinner_item, itemList);
            // Adaptateur  à créer selon vos besoins

            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);


            // Associer l'adaptateur à la ListView
            spinner.setAdapter(adapter);
        } catch (JSONException e) {
            e.printStackTrace();
            //Etat.setText(e.getMessage());
            // Gérer les erreurs d'analyse JSON ici
        }
        catch (ExecutionException | InterruptedException e) {
            e.printStackTrace();
        }
    }
    private class ProductRemoveTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {

            String url = "http://192.168.30.22/androidphp/delete_product.php?pid="+ codeProduit;

            String serverResponse = "";
            try {
                URL urlObj = new URL(url);
                HttpURLConnection conn = (HttpURLConnection) urlObj.openConnection();


                // Lecture de la réponse
                InputStream inputStream = conn.getInputStream();
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = bufferedReader.readLine()) != null) {
                    response.append(line);
                }

                bufferedReader.close();
                inputStream.close();

                // Réponse du serveur
                serverResponse = response.toString();
                // Faire quelque chose avec la réponse si nécessaire
                // Etat.setText(serverResponse);


                conn.disconnect();
            } catch (IOException e) {
                e.printStackTrace();
                serverResponse = "erreur";
                serverResponse = "Erreur: " + e.getMessage(); // Afficher le message d'erreur réel
                Etat.setText(serverResponse);
                // Gérer les erreurs ici
                //  Etat.setText("" + "erreur");
            }

            return serverResponse;
        }
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

        }
    }

    public void Supprimer_Produit(View V)
    {

        String Pstr;String Pelt[];
        Pstr=spinner.getSelectedItem().toString();
        Pelt=Pstr.split("-"); /*Pelt[0] contient le pid*/
        codeProduit=Pelt[0].toString();
        ProductRemoveTask tache=new ProductRemoveTask();
        tache.execute();

        try{ flux=tache.get(); //Récupération de la réponse de la page web php déclenchée (url)
            //Etat.setText(flux);

            // Analyse de la réponse JSON

            JSONObject jsonResponse = new JSONObject(flux);

            int succes=Integer.parseInt(jsonResponse.getString("success"));
            if(succes==1)
                Etat.setText(getResources().getString(R.string.label_succes)+"  "+codeProduit);
            else
                Etat.setText(getResources().getString(R.string.label_erreur)+"  "+codeProduit);




        } catch (JSONException e) {
            e.printStackTrace();
            //Etat.setText(e.getMessage());
            // Gérer les erreurs d'analyse JSON ici
        }
        catch (ExecutionException | InterruptedException e) {
            e.printStackTrace();
        }


    }
}