package first.app.bloomapp.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import first.app.bloomapp.data.model.Discovery
import first.app.bloomapp.data.repository.FirebaseDiscoveryRepository
import first.app.bloomapp.utils.ImgBBImageService // ✅ CHANGÉ
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DiscoveryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FirebaseDiscoveryRepository()
    private val imageService = ImgBBImageService(application) // ✅ CHANGÉ

    private val _discoveries = MutableStateFlow<List<Discovery>>(emptyList())
    val discoveries: StateFlow<List<Discovery>> = _discoveries.asStateFlow()

    private val _currentUserId = MutableStateFlow("")

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun setUserId(userId: String) {
        if (_currentUserId.value != userId) {
            _currentUserId.value = userId
            loadDiscoveries(userId)
        }
    }

    private fun loadDiscoveries(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAllDiscoveries(userId)
                .catch { e ->
                    Log.e("DiscoveryVM", "Error loading discoveries", e)
                    _isLoading.value = false
                }
                .collect { list ->
                    _discoveries.value = list
                    _isLoading.value = false
                }
        }
    }

    suspend fun addDiscovery(discovery: Discovery, imageUri: Uri): Result<String> {
        return try {
            _isLoading.value = true

            // Upload vers ImgBB
            val imageUrl = imageService.uploadImage(imageUri, discovery.userId)
            val discoveryWithUrl = discovery.copy(imagePath = imageUrl)
            val docId = repository.insertDiscovery(discoveryWithUrl)

            _isLoading.value = false
            Result.success(docId)
        } catch (e: Exception) {
            Log.e("DiscoveryVM", "Error adding discovery", e)
            _isLoading.value = false
            Result.failure(e)
        }
    }

    fun deleteDiscovery(discovery: Discovery) {
        viewModelScope.launch {
            try {
                imageService.deleteImage(discovery.imagePath)
                repository.deleteDiscovery(discovery)
            } catch (e: Exception) {
                Log.e("DiscoveryVM", "Error deleting discovery", e)
            }
        }
    }

    suspend fun getDiscoveryById(id: String): Discovery? {
        return repository.getDiscoveryById(id)
    }

    fun deleteAllDiscoveries() {
        viewModelScope.launch {
            val userId = _currentUserId.value
            if (userId.isNotEmpty()) {
                try {
                    _discoveries.value.forEach { discovery ->
                        imageService.deleteImage(discovery.imagePath)
                    }
                    repository.deleteAllDiscoveriesByUser(userId)
                } catch (e: Exception) {
                    Log.e("DiscoveryVM", "Error deleting all", e)
                }
            }
        }
    }
}
