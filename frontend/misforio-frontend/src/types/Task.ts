export interface Task 
{
  id: number;
  title: string;
  description?: string;
  status: string;
  usernames?: string[];
  managerEmail?: string;
  assignedCount: number;
  maxSlots: number;
}