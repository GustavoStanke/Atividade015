package com.senac.atividade015.ui.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.senac.atividade015.data.Photo
import com.senac.atividade015.data.PhotoDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class PhotosViewModel(private val photoDao: PhotoDao) : ViewModel() {

    fun getPhotos(tripId: Int): Flow<List<Photo>> {
        return photoDao.getPhotosByTrip(tripId)
    }

    fun addPhoto(tripId: Int, imagePath: String) {
        viewModelScope.launch {
            photoDao.insert(Photo(tripId = tripId, imagePath = imagePath))
        }
    }

    fun deletePhoto(photo: Photo) {
        viewModelScope.launch {
            photoDao.delete(photo)
        }
    }
}

class PhotosViewModelFactory(private val photoDao: PhotoDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PhotosViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PhotosViewModel(photoDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
