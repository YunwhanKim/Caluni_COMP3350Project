#!/usr/bin/env python3

"""
MARKERS: this script is NOT part of the main app and is not run at runtime. It is simply
a helper for generating the .csv file which is shipped with the app and used by DataSourceLocal.

This script converts the U of M course schedule for a specific semester as found at this link:
https://www.umanitoba.ca/registration/class-schedule. It also acquires description data from 
https://catalog.umanitoba.ca/course-search/.

It converts it into a .csv file that will be read in by the Caluni stub data source.
IMPORTANT: the CSV will be delimeted by a "|" character!

OUTPUT: Place the output .csv files into /app/src/main/resources.
"""

import argparse
import pandas as pd
import csv
import requests
from bs4 import BeautifulSoup
import json
from urllib.parse import quote
from concurrent.futures import ThreadPoolExecutor, as_completed

data = {
    "code": [],
    "number": [],
    "section": [],
    "crn": [],
    "title": [],
    "credit_hours": [],
    "campus": [],
    "start_date": [],
    "end_date": [],
    "start_time": [],
    "end_time": [],
    "days_of_week": [],
    "instructor": [],
    "semester": []
}

# Process column 1 in the spreadsheet
def process_course_column(excel_df):
    for cell in excel_df["COURSE"]:
        _array = cell.strip().split()
        _code = _array[0].upper()
        _number = _array[1].zfill(4)
        data["code"].append(_code)
        data["number"].append(_number)

# Process column 2
def process_section_crn_column(excel_df):
    for cell in excel_df["SECTION (CRN)"]:
        _array = cell.strip().split()
        _section = _array[0].upper()
        _crn = _array[1]
        _crn = int(_crn[_crn.find("(") + 1 : _crn.find(")")])
        data["section"].append(_section)
        data["crn"].append(_crn)

# Process column 3
def process_title_credit_hours_column(excel_df):
    for cell in excel_df["TITLE (CREDIT HOURS)"]:
        cell = cell.replace("\n", " ")
        _split = cell.rfind("(")
        _title = cell[:_split].strip()
        _credit_hours = float(cell[_split + 1 : cell.rfind(")")])
        data["title"].append(_title)
        data["credit_hours"].append(_credit_hours)

# Process column 4
def process_campus_column(excel_df):
    for cell in excel_df["CAMPUS"]:
        data["campus"].append(cell.strip().upper())

# Process column 6
def process_course_time_column(excel_df, year):
    _months = {
        "jan": "01",
        "feb": "02",
        "mar": "03",
        "apr": "04",
        "may": "05",
        "jun": "06",
        "jul": "07",
        "aug": "08",
        "sep": "09",
        "oct": "10",
        "nov": "11",
        "dec": "12"
    }

    for cell in excel_df["COURSE TIME"]:
        _start_date_iso = ""
        _end_date_iso = ""
        _start_time_iso = ""
        _end_time_iso = ""
        _days_of_week = ""

        # Case 0: course time string is blank
        if pd.isnull(cell):
            pass

        # Case 1: course time string has a specific date range and time range
        elif "," in cell:
            _date_range_string = cell.split(",")[0].strip()
            _date_range_start_string = _date_range_string.split("-")[0].strip()
            _date_range_end_string = _date_range_string.split("-")[1].strip()
            _start_date_iso = f"{year}-{_months[_date_range_start_string.split()[0].lower()]}-{_date_range_start_string.split()[1].strip().zfill(2)}"
            _end_date_iso = f"{year}-{_months[_date_range_end_string.split()[0].lower()]}-{_date_range_end_string.split()[1].strip().zfill(2)}"

            _open_parenthesis = cell.rfind("(")
            _time_range_string = cell[cell.find(",") + 1 : _open_parenthesis if _open_parenthesis != -1 else len(cell)].strip()
            _start_time_iso = _time_range_string.split("-")[0].strip()
            _end_time_iso = _time_range_string.split("-")[1].strip()

            # Case 1.1: string has days of week 
            if _open_parenthesis != -1:
                _days_of_week = cell[_open_parenthesis + 1:cell.rfind(")")]

        # Case 2: course only has date range (online courses)
        else:
            _date_range_string = cell.strip()
            _date_range_start_string = _date_range_string.split("-")[0].strip()
            _date_range_end_string = _date_range_string.split("-")[1].strip()
            _start_date_iso = f"{year}-{_months[_date_range_start_string.split()[0].lower()]}-{_date_range_start_string.split()[1].strip()}"
            _end_date_iso = f"{year}-{_months[_date_range_end_string.split()[0].lower()]}-{_date_range_end_string.split()[1].strip()}"

            # Case 2.1: course has date range and days of week range
            if "(" in cell:
                _days_of_week = cell[cell.rfind("(") + 1:cell.rfind(")")]

        data["start_date"].append(_start_date_iso)
        data["end_date"].append(_end_date_iso)
        data["start_time"].append(_start_time_iso)
        data["end_time"].append(_end_time_iso)
        data["days_of_week"].append(_days_of_week)

# Process column 7
def process_instructor_column(excel_df):
    for cell in excel_df["INSTRUCTOR"]:
        if pd.isnull(cell) or cell.strip() == "TBA":
            _instructor = ""
        else:
            _instructor = cell.strip()
        
        data["instructor"].append(_instructor)

# Add description column (not in spreadsheet, pulled from U of M API)
# Gets the course description only if that course is available from the API
def add_description_column(result):
    
    print("Retrieving course descriptions from U of M API...")

    BASE_URL = "https://catalog.umanitoba.ca/course-search/"
    API_URL = "https://catalog.umanitoba.ca/course-search/api/"

    # Helper function to get the available courses (codes + numbers) based on a list of course codes
    def get_available_courses():

        # Helper function to get the list of available course codes
        def get_available_course_codes():    
            available_course_codes = []
            response = requests.get(BASE_URL)
            soup = BeautifulSoup(response.text, "html.parser")
            select = soup.find("select", id="crit-subject") # I know that this dropdown exists at that URL
            for option in select.find_all("option"):
                value = option.get("value")
                if value != "":
                    available_course_codes.append(value)
    
            return available_course_codes

        # Helper to get courses for a single code
        def get_available_courses_from_code(code):
            params = {
                "page": "fose",
                "route": "search"
            }
            payload = {
                "other": {"srcdb": ""},
                "criteria": [{
                    "field": "subject",
                    "value": code
                }]
            }

            response = requests.post(API_URL, params=params, data=quote(json.dumps(payload)))
            print(code + " ", end="", flush=True)
            return [f'{code} {result["code"].split()[1].zfill(4)}' for result in response.json()["results"]]

        available_course_codes = get_available_course_codes()
        available_courses = []

        print("Retrieved available courses for code: ", end="", flush=True)
        with ThreadPoolExecutor(max_workers=10) as executor:
            results = executor.map(get_available_courses_from_code, available_course_codes)
            for courses in results:
                available_courses += courses

        # print(available_courses)
        return(available_courses)

    # Helper function to get the courses actually currently stored in the dataframe 'result'
    def get_actual_courses():
        actual_courses = []
        for row in result.itertuples():
            if f"{row.code} {row.number}" not in actual_courses:
                actual_courses.append(f"{row.code} {row.number}")
        return actual_courses

    # Helper function to get a course description given the course code
    def get_course_description_from_code(code):

        # Helper to the helper that strips html formatting from the string
        def strip_html_formatting(s):
            text = BeautifulSoup(s, "html.parser").get_text(separator=" ")
            return " ".join(text.split())

        params = {
            "page": "fose",
            "route": "details"
        }
        payload = {
            "group": f"code:{code}",
            "srcdb": ""
        }

        response = requests.post(API_URL, params=params, data=quote(json.dumps(payload)))
        result = strip_html_formatting(response.json()["description"])
        return (code, result)

    actual_courses = get_actual_courses()
    available_courses = get_available_courses()
    courses_to_be_handled = sorted(set(actual_courses) & set(available_courses))
    descriptions = {}

    with ThreadPoolExecutor(max_workers=10) as executor:
        print("\nGetting course description data from API. This may take a while...")

        # futures is a list of to-be-completed jobs
        futures = [executor.submit(get_course_description_from_code, course) for course in courses_to_be_handled]
        
        # Print status every time a future returns (i.e. that job was done)
        # enumerate() lets us count how many are done
        for i, future in enumerate(as_completed(futures), 1):
            descriptions[future.result()[0]] = future.result()[1]
            print(f"\r\033[2K{i} of {len(courses_to_be_handled)} courses completed.", end="", flush=True)

    print(f"\nUnable to get descriptions for {len(set(actual_courses) - set(courses_to_be_handled))} courses.")

    # Sort the dataframe
    result.sort_values(by=["code", "number", "semester", "section"], ascending=True, ignore_index=True)
    description_column = []
    course_buffer = []
    for row in result.itertuples():
        course_code = row.code + " " + str(row.number)
        if course_code in courses_to_be_handled and course_code not in course_buffer:
            description_column.append(descriptions[course_code])
            course_buffer.append(course_code)
        else:
            description_column.append("")

    result["description"] = description_column

# Add semester column (not in spreadsheet, acquired from user input)
def add_semester_column(excel_df, semester):
    data["semester"].extend([semester] * len(excel_df))

def main():

    parser = argparse.ArgumentParser()
    parser.add_argument("input_files", nargs="+", help="input .xlsx file(s)")
    parser.add_argument("-o", "--output", default="caluni_section_data.csv", help="output filename (.csv)")
    args = parser.parse_args()

    for input_file in args.input_files: 
        semester = input(f"Enter semester for {input_file} ([F|S|W]YYYY) >>> ").strip()
        year = int(semester[1:])

        excel_df = pd.read_excel(input_file)

        process_course_column(excel_df)
        process_section_crn_column(excel_df)
        process_title_credit_hours_column(excel_df)
        process_campus_column(excel_df)
        process_course_time_column(excel_df, year)
        process_instructor_column(excel_df)
        add_semester_column(excel_df, semester)

        print(f"Succesfully pulled data from .xlsx file {input_file}.")

    result = pd.DataFrame(data)     

    add_description_column(result)

    result.to_csv(args.output, sep = "|", index = False, quoting=csv.QUOTE_NONE)

    print(f"\nSuccessfuly converted file and wrote to output {args.output}.\n")
    print(result)

main()
