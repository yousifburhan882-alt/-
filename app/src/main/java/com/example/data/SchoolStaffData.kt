package com.example.data

import com.example.model.StaffDepartment
import com.example.model.StaffMemberInfo

object SchoolStaffData {

    val staffMembers: List<StaffMemberInfo> = listOf(
        StaffMemberInfo(
            id = "staff_01",
            order = 1,
            fullName = "یووسف بورهان",
            roleTitle = "بەڕێوەبەری قوتابخانە",
            department = StaffDepartment.MANAGEMENT,
            subjectHint = "بەڕێوەبردن"
        ),
        StaffMemberInfo(
            id = "staff_02",
            order = 2,
            fullName = "کانی ئازاد",
            roleTitle = "یاریدەدەری بەڕێوەبەر",
            department = StaffDepartment.MANAGEMENT,
            subjectHint = "بەڕێوەبردن"
        ),
        StaffMemberInfo(
            id = "staff_03",
            order = 3,
            fullName = "دڵشاد ئیبراهیم",
            roleTitle = "سەرپەرشتیاری کارگێڕی و پەروەردەیی",
            department = StaffDepartment.MANAGEMENT,
            subjectHint = "سەرپەرشتی"
        ),
        StaffMemberInfo(
            id = "staff_04",
            order = 4,
            fullName = "دانا ئیبراهیم",
            roleTitle = "یاریدەدەری تەکنیکی",
            department = StaffDepartment.MANAGEMENT,
            subjectHint = "تەکنیکی"
        ),
        StaffMemberInfo(
            id = "staff_05",
            order = 5,
            fullName = "شاهۆ حەمید",
            roleTitle = "بەرپرسی بەشی پەروەردەیی قوتابخانە",
            department = StaffDepartment.MANAGEMENT,
            subjectHint = "پەروەردەیی"
        ),
        StaffMemberInfo(
            id = "staff_06",
            order = 6,
            fullName = "ئەوین عەلی",
            roleTitle = "ڕێنماییکاری پەروەردەیی و دەروونی",
            department = StaffDepartment.COUNSELING,
            subjectHint = "ڕێنماییکاری"
        ),
        StaffMemberInfo(
            id = "staff_07",
            order = 7,
            fullName = "ڕێناز شوان",
            roleTitle = "مامۆستای کوردی",
            department = StaffDepartment.LANGUAGES,
            subjectHint = "کوردی"
        ),
        StaffMemberInfo(
            id = "staff_08",
            order = 8,
            fullName = "یەحیا خەلیل",
            roleTitle = "مامۆستای کوردی",
            department = StaffDepartment.LANGUAGES,
            subjectHint = "کوردی"
        ),
        StaffMemberInfo(
            id = "staff_09",
            order = 9,
            fullName = "عامر ئەحمەد",
            roleTitle = "مامۆستای بیرکاری",
            department = StaffDepartment.MATH_SCIENCE,
            subjectHint = "بیرکاری"
        ),
        StaffMemberInfo(
            id = "staff_10",
            order = 10,
            fullName = "هۆنیا محەمەد",
            roleTitle = "مامۆستای بیرکاری",
            department = StaffDepartment.MATH_SCIENCE,
            subjectHint = "بیرکاری"
        ),
        StaffMemberInfo(
            id = "staff_11",
            order = 11,
            fullName = "سەیران ئەحمەد",
            roleTitle = "مامۆستای ئینگلیزی",
            department = StaffDepartment.LANGUAGES,
            subjectHint = "ئینگلیزی"
        ),
        StaffMemberInfo(
            id = "staff_12",
            order = 12,
            fullName = "بەناز مەجید",
            roleTitle = "مامۆستای ئینگلیزی",
            department = StaffDepartment.LANGUAGES,
            subjectHint = "ئینگلیزی"
        ),
        StaffMemberInfo(
            id = "staff_13",
            order = 13,
            fullName = "مازیار سیروان",
            roleTitle = "مامۆستای ئینگلیزی",
            department = StaffDepartment.LANGUAGES,
            subjectHint = "ئینگلیزی"
        ),
        StaffMemberInfo(
            id = "staff_14",
            order = 14,
            fullName = "ڕەیان عەلی",
            roleTitle = "مامۆستای زانست",
            department = StaffDepartment.MATH_SCIENCE,
            subjectHint = "زانست"
        ),
        StaffMemberInfo(
            id = "staff_15",
            order = 15,
            fullName = "مەیسەم لوقمان",
            roleTitle = "مامۆستای زانست",
            department = StaffDepartment.MATH_SCIENCE,
            subjectHint = "زانست"
        ),
        StaffMemberInfo(
            id = "staff_16",
            order = 16,
            fullName = "نوسەیبە لوقمان",
            roleTitle = "مامۆستای زانست",
            department = StaffDepartment.MATH_SCIENCE,
            subjectHint = "زانست"
        ),
        StaffMemberInfo(
            id = "staff_17",
            order = 17,
            fullName = "فیردەوس عومەر",
            roleTitle = "مامۆستای ئایین",
            department = StaffDepartment.HUMANITIES_ARTS,
            subjectHint = "ئایین"
        ),
        StaffMemberInfo(
            id = "staff_18",
            order = 18,
            fullName = "ئارەزوو حەسەن",
            roleTitle = "مامۆستای کۆمەڵایەتی و کارامەیی",
            department = StaffDepartment.HUMANITIES_ARTS,
            subjectHint = "کۆمەڵایەتی"
        ),
        StaffMemberInfo(
            id = "staff_19",
            order = 19,
            fullName = "جوانی ئازاد",
            roleTitle = "مامۆستای هونەر",
            department = StaffDepartment.HUMANITIES_ARTS,
            subjectHint = "هونەر"
        ),
        StaffMemberInfo(
            id = "staff_20",
            order = 20,
            fullName = "سازگار عەبدوڕڕەحمان",
            roleTitle = "مامۆستای وەرزش",
            department = StaffDepartment.HUMANITIES_ARTS,
            subjectHint = "وەرزش"
        )
    )

    fun findStaff(id: String): StaffMemberInfo? = staffMembers.firstOrNull { it.id == id }
}
