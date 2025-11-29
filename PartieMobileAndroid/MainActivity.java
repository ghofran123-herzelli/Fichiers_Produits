package com.example.elayech.produits;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }
    public void AfficherTout(View V)
    {
        Intent intent= new Intent(this,AfficherTousLesProduits.class);
        startActivity(intent);
    }
    public void AjouterProduit(View V)
    {
        Intent intent= new Intent(this,AjouterProduit.class);
        startActivity(intent);
    }
    public void SupprimerProduit(View V)
    {
        Intent intent= new Intent(this,SupprimerProduit.class);
        startActivity(intent);
    }
}