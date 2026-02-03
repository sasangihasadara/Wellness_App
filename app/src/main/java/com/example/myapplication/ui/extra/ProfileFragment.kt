package com.example.myapplication.ui.profile

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.ui.extra.ChangePassword
import com.example.myapplication.ui.extra.SignUp

class ProfileFragment : Fragment() {

    private lateinit var ivAvatar: ImageView
    private lateinit var btnChangePhoto: Button
    private lateinit var btnChangePassword: Button
    private lateinit var btnSignOut: Button

    private var selectedImageUri: Uri? = null

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val uri = result.data?.data
                if (uri != null) {
                    selectedImageUri = uri
                    ivAvatar.setImageURI(uri)
                }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.activity_profile_fragment, container, false)

        ivAvatar = view.findViewById(R.id.ivAvatar)
        btnChangePhoto = view.findViewById(R.id.btnChangePhoto)
        btnChangePassword = view.findViewById(R.id.btnChangePassword)
        btnSignOut = view.findViewById(R.id.btnSignOut)

        // 🖼️ Pick image from gallery
        btnChangePhoto.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            pickImageLauncher.launch(intent)
        }

        // 🔒 Change password
        btnChangePassword.setOnClickListener {
            startActivity(Intent(requireContext(), ChangePassword::class.java))
        }

        // 🚪 Sign out
        btnSignOut.setOnClickListener {
            startActivity(Intent(requireContext(), SignUp::class.java))
            requireActivity().finish()
        }

        return view
    }
}
