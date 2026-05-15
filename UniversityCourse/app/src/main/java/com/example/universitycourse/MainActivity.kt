package com.example.universitycourse

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var rvCourses: RecyclerView
    private lateinit var etSearch: EditText

    private lateinit var rgSort: RadioGroup
    private lateinit var rbCodeAsc: RadioButton
    private lateinit var rbCreditsDesc: RadioButton

    private lateinit var rgSemester: RadioGroup
    private lateinit var rbAll: RadioButton
    private lateinit var rbFall: RadioButton
    private lateinit var rbSpring: RadioButton

    private lateinit var adapter: CourseAdapter

    private var courseList = mutableListOf<Course>()
    private var filteredList = mutableListOf<Course>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Views
        rvCourses = findViewById(R.id.rvCourses)
        etSearch = findViewById(R.id.etSearch)

        rgSort = findViewById(R.id.rgSort)
        rbCodeAsc = findViewById(R.id.rbCodeAsc)
        rbCreditsDesc = findViewById(R.id.rbCreditsDesc)

        rgSemester = findViewById(R.id.rgSemester)
        rbAll = findViewById(R.id.rbAll)
        rbFall = findViewById(R.id.rbFall)
        rbSpring = findViewById(R.id.rbSpring)

        // Load courses
        loadCourses()
        filteredList = courseList.toMutableList()

        // Adapter
        adapter = CourseAdapter(filteredList) { selectedCourse ->
            val details = "Code: ${selectedCourse.code}\n" +
                    "Name: ${selectedCourse.name}\n" +
                    "Credits: ${selectedCourse.credits}\n" +
                    "Semester: ${selectedCourse.semester}"

            Toast.makeText(this, details, Toast.LENGTH_LONG).show()
        }

        rvCourses.layoutManager = LinearLayoutManager(this)
        rvCourses.adapter = adapter

        setupSemesterFilter()
        setupSearch()
        setupSorting()
    }

    private fun loadCourses() {
        courseList = mutableListOf(
            Course("CENG 101", "Algorithms and Programming with Java I", 4, "Fall"),
            Course("CENG 102", "Algorithms and Programming with Java II", 5, "Spring"),
            Course("CENG 213", "Data Structures and Algorithms", 3, "Fall"),
            Course("CENG 256", "Formal Languages and Automata Theory", 3, "Spring"),
            Course("CENG 301", "Operating Systems", 3, "Fall"),
            Course("CENG 336", "Computer Networks", 3, "Spring"),
            Course("CENG 361", "Web Design and Programming", 3, "Fall"),
            Course("SENG 324", "Software Design Patterns", 3, "Spring"),
            Course("PHYS 101", "Physics I", 4, "Fall"),
            Course("PHYS 102", "Physics II", 4, "Spring")
        )
    }



    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilters()
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }



    private fun setupSemesterFilter() {
        rgSemester.setOnCheckedChangeListener { _, _ ->
            applyFilters()
        }
    }



    private fun setupSorting() {
        rgSort.setOnCheckedChangeListener { _, _ ->
            applyFilters()
        }
    }



    private fun applyFilters() {

        val query = etSearch.text.toString().lowercase()


        var result = courseList.filter {
            it.code.lowercase().contains(query) ||
                    it.name.lowercase().contains(query)
        }


        result = when (rgSemester.checkedRadioButtonId) {
            R.id.rbFall -> result.filter { it.semester == "Fall" }
            R.id.rbSpring -> result.filter { it.semester == "Spring" }
            else -> result // All
        }


        result = when (rgSort.checkedRadioButtonId) {
            R.id.rbCodeAsc -> result.sortedBy { it.code }
            R.id.rbCreditsDesc -> result.sortedByDescending { it.credits }
            else -> result
        }

        filteredList = result.toMutableList()
        adapter.updateList(filteredList)
    }
}
