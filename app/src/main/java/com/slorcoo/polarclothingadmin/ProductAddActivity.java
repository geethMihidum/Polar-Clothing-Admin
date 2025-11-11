package com.slorcoo.polarclothingadmin;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.media.Image;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.slorcoo.polarclothingadmin.model.Item;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ProductAddActivity extends AppCompatActivity {

    public static final String TAG=ProductAddActivity.class.getName();
    private ImageButton imageButton;
    private FirebaseStorage storage;
    private FirebaseFirestore firestore;
    private Uri imagePath;
    String selectedType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_add);

        Spinner spinner = findViewById(R.id.spinner);

        List<String> items = new ArrayList<>();
        items.add("Select");
        items.add("womansCloths");
        items.add("mensCloths");
        items.add("kidsCloths");
        items.add("accessories");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                String selectedItem = (String) parentView.getItemAtPosition(position);
                Toast.makeText(getApplicationContext(), "Selected Item: " + selectedItem, Toast.LENGTH_SHORT).show();
               selectedType=selectedItem;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {

            }
        });

//        findViewById(R.id.radioGroup).setOnFocusChangeListener(new View.OnFocusChangeListener() {
//            @Override
//            public void onFocusChange(View v, boolean hasFocus) {
//
//            }
//        });

         EditText textName,textColor,textPrice,textsize;

         textName=findViewById(R.id.editTextName);
         textColor=findViewById(R.id.editTextColor);
         textPrice=findViewById(R.id.editTextPrice);
         textsize=findViewById(R.id.editTextSize);



        firestore=FirebaseFirestore.getInstance();
        storage=FirebaseStorage.getInstance();

        imageButton=findViewById(R.id.imageButton);
        imageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent();
                intent.setType("image/*");
                intent.setAction(Intent.ACTION_GET_CONTENT);

                activityResultLauncher.launch(Intent.createChooser(intent,"Select Image"));

            }
        });

        findViewById(R.id.addProduct).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name=textName.getText().toString();
                String color=textColor.getText().toString();
                String price=textPrice.getText().toString();
                String size=textsize.getText().toString();

                String imageId= UUID.randomUUID().toString();



                if (selectedType!="Select"){

                    Item item=new Item(name,color,size,price,imageId);

                    ProgressDialog dialog=new ProgressDialog(ProductAddActivity.this);
                    dialog.setMessage("Adding new Product....");
                    dialog.setCancelable(false);
                    dialog.show();

                    firestore.collection(selectedType).add(item)
                            .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                @Override
                                public void onSuccess(DocumentReference documentReference) {
                                    if (imagePath!=null){
                                        dialog.setMessage("Uploading Image");
                                        StorageReference reference = storage.getReference("product_images").child(imageId);
                                        reference.putFile(imagePath).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                                            @Override
                                            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                                                dialog.dismiss();
                                                textName.setText("");
                                                textPrice.setText("");
                                                textColor.setText("");
                                                textsize.setText("");
                                                Toast.makeText(getApplicationContext(),"New Product Added SuccessFully",Toast.LENGTH_SHORT).show();
                                            }
                                        }).addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                dialog.dismiss();
                                                Toast.makeText(getApplicationContext(),e.getMessage(),Toast.LENGTH_LONG).show();
                                            }
                                        }).addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
                                            @Override
                                            public void onProgress(@NonNull UploadTask.TaskSnapshot snapshot) {
                                                double progress=(100.0*snapshot.getBytesTransferred())/snapshot.getTotalByteCount();
                                                dialog.setMessage("Uploading "+(int)progress+"%");
                                            }
                                        });
                                    }
                                }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    dialog.dismiss();
                                    Toast.makeText(getApplicationContext(),e.getMessage(),Toast.LENGTH_LONG).show();
                                }
                            });
                }else {
                    Toast.makeText(ProductAddActivity.this,"You must Select a item type first",Toast.LENGTH_LONG).show();
                }


            }
        });


    }

    ActivityResultLauncher<Intent> activityResultLauncher=registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode()== Activity.RESULT_OK){
                        imagePath=result.getData().getData();
                        Log.i(TAG, "Image Path : "+imagePath.getPath());
                        Picasso.get().load(imagePath).fit() .centerCrop().into(imageButton);

                    }
                }
            }
    );
}