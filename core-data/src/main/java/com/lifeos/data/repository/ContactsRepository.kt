package com.lifeos.data.repository

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.ContactsContract
import com.lifeos.common.Result
import com.lifeos.domain.model.Contact
import com.lifeos.domain.model.ContactEmail
import com.lifeos.domain.model.ContactPhone
import com.lifeos.domain.model.EmailType
import com.lifeos.domain.model.PhoneType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactsRepository @Inject constructor(
    private val context: Context
) {

    private val contentResolver: ContentResolver = context.contentResolver

    /**
     * Fetches all contacts from the device ContactsProvider
     * Returns a list of Contact domain models mapped from device contacts
     */
    suspend fun fetchDeviceContacts(): Result<List<Contact>> = withContext(Dispatchers.IO) {
        try {
            val contacts = mutableListOf<Contact>()

            // Query main contacts table
            val projection = arrayOf(
                ContactsContract.Contacts._ID,
                ContactsContract.Contacts.DISPLAY_NAME,
                ContactsContract.Contacts.HAS_PHONE_NUMBER,
                ContactsContract.Contacts.PHOTO_URI,
                ContactsContract.Contacts.STARRED
            )

            val cursor = contentResolver.query(
                ContactsContract.Contacts.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.Contacts.DISPLAY_NAME} ASC"
            )

            cursor?.use { c ->
                while (c.moveToNext()) {
                    val id = c.getString(c.getColumnIndexOrThrow(ContactsContract.Contacts._ID))
                    val displayName = c.getString(c.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME))
                    val hasPhone = c.getInt(c.getColumnIndexOrThrow(ContactsContract.Contacts.HAS_PHONE_NUMBER)) > 0
                    val photoUri = c.getString(c.getColumnIndexOrThrow(ContactsContract.Contacts.PHOTO_URI))
                    val isStarred = c.getInt(c.getColumnIndexOrThrow(ContactsContract.Contacts.STARRED)) > 0

                    // Fetch phones for this contact
                    val phones = if (hasPhone) fetchPhones(id) else emptyList<ContactPhone>()

                    // Fetch emails for this contact
                    val emails = fetchEmails(id)

                    // Fetch structured name
                    val (firstName, lastName) = parseName(displayName)

                    // Fetch birthday and other events
                    val birthday = fetchBirthday(id)

                    val contact = Contact(
                        id = UUID.randomUUID().toString(),
                        systemContactId = id,
                        displayName = displayName,
                        firstName = firstName,
                        lastName = lastName,
                        emails = emails,
                        phones = phones,
                        birthday = birthday,
                        photoUri = photoUri,
                        favorite = isStarred,
                        createdAt = Instant.now(),
                        updatedAt = Instant.now()
                    )

                    contacts.add(contact)
                }
            }

            Result.success(contacts)
        } catch (e: SecurityException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun fetchPhones(contactId: String): List<ContactPhone> = withContext(Dispatchers.IO) {
        val phones = mutableListOf<ContactPhone>()
        val phoneCursor = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.TYPE,
                ContactsContract.CommonDataKinds.Phone.IS_PRIMARY
            ),
            "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
            arrayOf(contactId),
            null
        )

        phoneCursor?.use { c ->
            while (c.moveToNext()) {
                val number = c.getString(c.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
                val type = c.getInt(c.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.TYPE))
                val isPrimary = c.getInt(c.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.IS_PRIMARY)) > 0

                val phoneType = when (type) {
                    ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE -> PhoneType.MOBILE
                    ContactsContract.CommonDataKinds.Phone.TYPE_HOME -> PhoneType.HOME
                    ContactsContract.CommonDataKinds.Phone.TYPE_WORK -> PhoneType.WORK
                    else -> PhoneType.OTHER
                }

                phones.add(ContactPhone(
                    number = number,
                    type = phoneType,
                    primary = isPrimary
                ))
            }
        }
        phones
    }

    private suspend fun fetchEmails(contactId: String): List<ContactEmail> = withContext(Dispatchers.IO) {
        val emails = mutableListOf<ContactEmail>()
        val emailCursor = contentResolver.query(
            ContactsContract.CommonDataKinds.Email.CONTENT_URI,
            arrayOf(
                ContactsContract.CommonDataKinds.Email.ADDRESS,
                ContactsContract.CommonDataKinds.Email.TYPE,
                ContactsContract.CommonDataKinds.Email.IS_PRIMARY
            ),
            "${ContactsContract.CommonDataKinds.Email.CONTACT_ID} = ?",
            arrayOf(contactId),
            null
        )

        emailCursor?.use { c ->
            while (c.moveToNext()) {
                val address = c.getString(c.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Email.ADDRESS))
                val type = c.getInt(c.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Email.TYPE))
                val isPrimary = c.getInt(c.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Email.IS_PRIMARY)) > 0

                val emailType = when (type) {
                    ContactsContract.CommonDataKinds.Email.TYPE_HOME -> EmailType.HOME
                    ContactsContract.CommonDataKinds.Email.TYPE_WORK -> EmailType.WORK
                    ContactsContract.CommonDataKinds.Email.TYPE_MOBILE -> EmailType.MOBILE
                    else -> EmailType.OTHER
                }

                emails.add(ContactEmail(
                    address = address,
                    type = emailType,
                    primary = isPrimary
                ))
            }
        }
        emails
    }

    private suspend fun fetchBirthday(contactId: String): LocalDate? = withContext(Dispatchers.IO) {
        val cursor = contentResolver.query(
            ContactsContract.Data.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Event.START_DATE),
            "${ContactsContract.Data.CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} = ? AND ${ContactsContract.CommonDataKinds.Event.TYPE} = ?",
            arrayOf(
                contactId,
                ContactsContract.CommonDataKinds.Event.CONTENT_ITEM_TYPE,
                ContactsContract.CommonDataKinds.Event.TYPE_BIRTHDAY.toString()
            ),
            null
        )

        cursor?.use { c ->
            if (c.moveToNext()) {
                val dateString = c.getString(c.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Event.START_DATE))
                return@withContext try {
                    LocalDate.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE)
                } catch (e: Exception) {
                    // Try parsing MM-dd format (year-less birthdays)
                    try {
                        val formatter = DateTimeFormatter.ofPattern("MM-dd")
                        LocalDate.parse(dateString, formatter)
                    } catch (e2: Exception) {
                        null
                    }
                }
            }
        }
        null
    }

    private fun parseName(displayName: String): Pair<String?, String?> {
        val parts = displayName.trim().split(" ")
        return when (parts.size) {
            0 -> null to null
            1 -> parts[0] to null
            else -> parts[0] to parts.drop(1).joinToString(" ")
        }
    }
}