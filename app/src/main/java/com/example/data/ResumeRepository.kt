package com.example.data

import kotlinx.coroutines.flow.Flow

class ResumeRepository(private val resumeDao: ResumeDao) {
    val allResumes: Flow<List<Resume>> = resumeDao.getAllResumes()

    suspend fun getResumeById(id: Int): Resume? {
        return resumeDao.getResumeById(id)
    }

    suspend fun insertResume(resume: Resume): Long {
        return resumeDao.insertResume(resume)
    }

    suspend fun updateResume(resume: Resume) {
        resumeDao.updateResume(resume)
    }

    suspend fun deleteResume(resume: Resume) {
        resumeDao.deleteResume(resume)
    }

    suspend fun deleteResumeById(id: Int) {
        resumeDao.deleteResumeById(id)
    }
}
