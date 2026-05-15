package com.kumbarakala.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.kumbarakala.model.Artisan;
import com.kumbarakala.model.DataRepository;
import com.kumbarakala.util.PrefsManager;

public class ArtisanViewModel extends AndroidViewModel {

    private final PrefsManager prefs;
    private final MutableLiveData<Artisan> artisan = new MutableLiveData<>();

    public ArtisanViewModel(@NonNull Application application) {
        super(application);
        prefs = new PrefsManager(application);

        Artisan def = DataRepository.getDefaultArtisan();
        String savedName  = prefs.getArtisanName(def.getName());
        String savedPhone = prefs.getArtisanPhone(def.getPhone());
        def.setName(savedName);
        def.setPhone(savedPhone);
        artisan.setValue(def);
    }

    public MutableLiveData<Artisan> getArtisan() { return artisan; }

    public void updateName(String name) {
        Artisan a = artisan.getValue();
        if (a != null) {
            a.setName(name);
            prefs.saveArtisanName(name);
        }
    }

    public void updatePhone(String phone) {
        Artisan a = artisan.getValue();
        if (a != null) {
            a.setPhone(phone);
            prefs.saveArtisanPhone(phone);
        }
    }

    public String getName() {
        Artisan a = artisan.getValue();
        return a != null ? a.getName() : "";
    }

    public String getPhone() {
        Artisan a = artisan.getValue();
        return a != null ? a.getPhone() : "";
    }
}
