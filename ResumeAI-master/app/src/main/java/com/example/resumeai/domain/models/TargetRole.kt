package com.example.resumeai.domain.models

/**
 * Predefined target roles the user can select.
 * Each role carries a set of keywords that the ATS analyzer looks for.
 */
enum class TargetRole(val displayName: String, val keywords: List<String>) {
    ANDROID_DEVELOPER(
        displayName = "Android Developer",
        keywords = listOf(
            "kotlin", "java", "android", "jetpack compose", "mvvm",
            "coroutines", "room", "retrofit", "hilt", "dagger",
            "material design", "unit testing", "ci/cd", "git",
            "agile", "rest api", "firebase", "gradle", "sdk", "xml"
        )
    ),
    DATA_ANALYST(
        displayName = "Data Analyst",
        keywords = listOf(
            "sql", "python", "tableau", "power bi", "excel",
            "data visualization", "statistics", "etl", "pandas",
            "machine learning", "r", "data modeling", "dashboards",
            "reporting", "analysis", "bigquery", "jupyter", "numpy",
            "a/b testing", "kpi"
        )
    ),
    PROJECT_MANAGER(
        displayName = "Project Manager",
        keywords = listOf(
            "agile", "scrum", "kanban", "jira", "stakeholder",
            "budget", "risk management", "pmp", "timeline",
            "cross-functional", "communication", "leadership",
            "roadmap", "milestones", "resource allocation", "sprint",
            "waterfall", "confluence", "gantt", "okr"
        )
    ),
    WEB_DEVELOPER(
        displayName = "Web Developer",
        keywords = listOf(
            "javascript", "typescript", "react", "html", "css",
            "node.js", "rest api", "graphql", "git", "webpack",
            "responsive design", "testing", "ci/cd", "docker",
            "aws", "tailwind", "next.js", "vue", "angular", "agile"
        )
    ),
    UI_UX_DESIGNER(
        displayName = "UI/UX Designer",
        keywords = listOf(
            "figma", "sketch", "adobe xd", "user research",
            "wireframing", "prototyping", "usability testing",
            "design systems", "interaction design", "accessibility",
            "responsive design", "typography", "color theory",
            "information architecture", "user journey", "persona",
            "heuristic evaluation", "a/b testing", "html", "css"
        )
    );

    companion object {
        fun fromDisplayName(name: String): TargetRole? =
            entries.find { it.displayName == name }
    }
}

