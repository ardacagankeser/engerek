import sys
import re
import os

def update_task_status(task_id, file_path='TASKS.md'):
    """
    Updates the status of a specific task to COMPLETED in TASKS.md,
    checks all verification items, and updates global statistics.
    """
    
    if not os.path.exists(file_path):
        print(f"Error: File '{file_path}' not found.")
        sys.exit(1)

    with open(file_path, 'r', encoding='utf-8') as f:
        lines = f.readlines()

    task_found = False
    in_target_task = False
    new_lines = []
    
    # Regex for detecting task headers
    task_header_re = re.compile(r'^## Task (T-\d+)')
    
    # 1. Update Task Status and Checklist
    for line in lines:
        match = task_header_re.match(line)
        if match:
            current_task_id = match.group(1)
            if current_task_id == task_id:
                task_found = True
                in_target_task = True
            else:
                in_target_task = False
        
        if in_target_task:
            # Update Verification Checklist items
            if line.strip().startswith('- [ ]'):
                line = line.replace('- [ ]', '- [x]', 1)
            
            # Update Status
            if line.strip() == 'COMPLETED' or line.strip() == 'PENDING' or line.strip() == 'IN_PROGRESS' or line.strip() == 'BLOCKED':
                # We are looking for the status line. 
                # Usually it follows "### Status". But here we just see the value lines based on the file format.
                # Let's be deeper: The format shows "### Status" then next line is the status.
                # However, to be safe, let's look for the specific "### Status" block or just replace the status value if we can identify it.
                # A safer approach for the "Status" value:
                pass 

        new_lines.append(line)

    if not task_found:
        print(f"Error: Task {task_id} not found.")
        sys.exit(1)

    # Second pass: Robustly handle Status update for the specific task and recalculate stats
    # We need to process lines again or handle it better in the first pass.
    # Let's refine the one-pass approach or do a clean index-based manipulation.
    
    # Improved Strategy:
    # 1. Read all content.
    # 2. Find the start and end of the target task.
    # 3. Inside that range:
    #    a. Replace "- [ ]" with "- [x]"
    #    b. Find "### Status" line, and ensure the NEXT non-empty line is "COMPLETED"
    
    final_lines = []
    iterator = iter(new_lines) # Use the lines from first pass/original
    
    # Actually, let's just use the original lines and logic again for clarity
    
    output_lines = []
    i = 0
    while i < len(lines):
        line = lines[i]
        match = task_header_re.match(line)
        
        if match and match.group(1) == task_id:
            output_lines.append(line)
            i += 1
            # Process strictly inside this task until next task or end of file
            while i < len(lines):
                sub_line = lines[i]
                if task_header_re.match(sub_line):
                    # Start of next task, break loop
                    break
                
                # Update checklist
                if sub_line.strip().startswith('- [ ]'):
                    output_lines.append(sub_line.replace('- [ ]', '- [x]', 1))
                # Update status
                elif sub_line.strip() == '### Status':
                    output_lines.append(sub_line)
                    # Next line(s) might be empty, find the status value line
                    i += 1
                    while i < len(lines) and lines[i].strip() == '':
                        output_lines.append(lines[i])
                        i += 1
                    # Now lines[i] should be the status value
                    if i < len(lines):
                        # Replace whatever status is there with COMPLETED
                        output_lines.append("COMPLETED\n")
                    # Done updating status for this task
                else:
                    output_lines.append(sub_line)
                i += 1
            continue # Continue outer loop (which will process the next task header)
        
        output_lines.append(line)
        i += 1

    # 2. Recalculate Statistics
    total_tasks = 0
    completed = 0
    in_progress = 0
    blocked = 0
    pending = 0
    
    # We need to scan the *new* content (output_lines) to count correctly
    # But wait, counting from output_lines is tricky because we just constructed it.
    # Let's count by iterating through the processed lines.
    
    # State machine for counting
    current_status = None
    
    # Re-scan output_lines to count. This is safer than trying to track state during modification.
    scan_iter = iter(output_lines)
    for line in scan_iter:
        if task_header_re.match(line):
            total_tasks += 1
            found_status = False
            # Look ahead for status
            temp_status = None
            
            # We need to peek ahead without consuming the outer iterator too much? 
            # Actually, simpler: just regex search the whole block? No, line by line is fine.
            # Let's iterate and keep track of the *last seen* status for the *current* task?
            # No, tasks are sequential. 
            pass

    # Better stats counting approach:
    # Join the lines and use regex on blocks or parse properly.
    # Given the format is consistent: "### Status"\n\nVALUE
    
    content = "".join(output_lines)
    
    # Count occurrences based on the specific format structure associated with tasks
    # Assuming "### Status" is followed by the status text
    # But there might be newlines.
    
    # Let's iterate line by line to be robust
    count_completed = 0
    count_pending = 0
    count_inprogress = 0
    count_blocked = 0
    
    status_expecting = False
    
    for line in output_lines:
        s_line = line.strip()
        if s_line == "### Status":
            status_expecting = True
        elif status_expecting and s_line:
            # This is the status line
            if s_line == "COMPLETED":
                count_completed += 1
            elif s_line == "PENDING":
                count_pending += 1
            elif s_line == "IN_PROGRESS":
                count_inprogress += 1
            elif s_line == "BLOCKED":
                count_blocked += 1
            status_expecting = False # Reset
            
    # Total tasks is simply the number of "## Task T-" lines
    count_total = sum(1 for line in output_lines if task_header_re.match(line))
    
    # 3. Update Header Stats
    # Header format:
    # **Total Tasks:** 30
    # **Completed:** 15
    # **In Progress:** 0
    # **Blocked:** 0
    # **Pending:** 15
    
    final_output = []
    header_updated = False
    
    for line in output_lines:
        if "**Total Tasks:**" in line:
            final_output.append(f"**Total Tasks:** {count_total}\n")
        elif "**Completed:**" in line:
            final_output.append(f"**Completed:** {count_completed}\n")
        elif "**In Progress:**" in line:
            final_output.append(f"**In Progress:** {count_inprogress}\n")
        elif "**Blocked:**" in line:
            final_output.append(f"**Blocked:** {count_blocked}\n")
        elif "**Pending:**" in line:
            final_output.append(f"**Pending:** {count_pending}\n")
        else:
            final_output.append(line)
            
    # Write back to file
    with open(file_path, 'w', encoding='utf-8') as f:
        f.writelines(final_output)

    print(f"Updated Task {task_id} to COMPLETED.")
    print(f"Stats updated: Total={count_total}, Completed={count_completed}, Pending={count_pending}, InProgress={count_inprogress}, Blocked={count_blocked}")

if __name__ == "__main__":
    if len(sys.argv) < 2 or len(sys.argv) > 3:
        print("Usage: python update_task_status.py <Task-ID> [File-Path]")
        sys.exit(1)
    
    task_id = sys.argv[1]
    file_path = sys.argv[2] if len(sys.argv) == 3 else 'TASKS.md'
    update_task_status(task_id, file_path)
