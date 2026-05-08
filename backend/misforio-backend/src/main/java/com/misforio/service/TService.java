package com.misforio.service;
import com.misforio.dto.task.RequestDTO;
import com.misforio.dto.task.TCreateDTO;
import com.misforio.dto.task.TUpdateDTO;
import com.misforio.exception.ConflictException;
import com.misforio.exception.NotFoundException;
import com.misforio.model.*;
import com.misforio.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TService
{
    private final TRepository tRepository;
    private final URepository uRepository;
    private final PRepository pRepository;
    private final TARRepositorty reqRepository;
    private final UPRepository upRepository;
    private final NotifiService notifiService;
    private final PService pService;
    private boolean isManagerOrOwner(Role role, Task task, User user)
    {
        return role == Role.OWNER || task.getManager().getId().equals(user.getId());
    }
    private boolean isAssigned(Task task, User user)
    {
        return task.getAssignedUsers().contains(user);
    }
    //Tworzenie taska
    public Task create(Long projectId, TCreateDTO dto, String username) {
        //przypisanie i sprawdzanie
        Project project = pRepository.findByIdAndDeletedFalse(projectId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono projektu"));
        User creator = uRepository.findByEmailAndDeletedFalse(username)
                .orElseThrow(()->new RuntimeException("Nie znaleziono użytkownika"));
        if(dto.maxSlots()<=0)
        {
            throw new IllegalArgumentException("musi być więcej niż 0");
        }
        if(dto.deadline()!=null && dto.deadline().isBefore(LocalDateTime.now()))
        {
            throw new IllegalArgumentException("Deadline nie może być w przeszłości");
        }
        List<User> users= dto.userIds().stream()
                .map(id->uRepository.findByIdAndDeletedFalse(id)
                        .orElseThrow(()->new RuntimeException("Nie znaleziono użytkownika"+id)))
                .toList();
        TaskStatus status;

        //ustawienie statusu
        if (users != null && !users.isEmpty())
        {
            status = TaskStatus.IN_PROGRESS;
        }
        else
        {
            status = TaskStatus.TODO;
        }
        User manager;
        if(dto.managerId()!=null)
        {
            manager = uRepository.findByIdAndDeletedFalse(dto.managerId())
                    .orElseThrow(()->new RuntimeException("Nie znaleziono managera"));

        }
        else if(!users.isEmpty())
        {
            manager = users.get(0);
        }
        else
        {
            manager = creator;
        }
        //builder
        Task task = Task.builder()
                .title(dto.title())
                .description(dto.description())
                .status(status)
                .project(project)
                .assignedUsers(users)
                .manager(manager)
                .maxSlots(dto.maxSlots())
                .deadline(dto.deadline())
                .createdAt(LocalDateTime.now())
                .createdBy(creator)
                .deleted(false)
                .build();
        return tRepository.save(task);
    }

    // Aktualizacja statusów taska
    public Task update(Long taskId, TaskStatus status, String note, String fileUrl, String username)
    {
        Task utask = tRepository.findByIdAndDeletedFalse(taskId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono taska"));
        User user = uRepository.findByEmailAndDeletedFalse(username)

                .orElseThrow(()-> new RuntimeException("Nie znaleziono użytkownika"));
        Role role = pService.getUserRoleInProject(username, utask.getProject().getId());
        boolean assigned = utask.getAssignedUsers().contains(user);
        boolean isManager = utask.getManager() != null &&
                utask.getManager().getId().equals(user.getId());
        boolean isOwner = role == Role.OWNER;
        if(role == Role.WORKER && !isManager)
        {
            if(!assigned)
                throw new RuntimeException("Nie jesteś przypisany");

            if(utask.getStatus() != TaskStatus.IN_PROGRESS || status != TaskStatus.ACCEPTANCE)
                throw new RuntimeException("Worker może tylko wysłać do ACCEPTANCE");

            if ((note == null || note.isBlank()) && (fileUrl == null || fileUrl.isBlank()))
                throw new RuntimeException("Dodaj opis lub plik");

            utask.setNote(note);
            utask.setUrl(fileUrl);
            utask.setStatus(TaskStatus.ACCEPTANCE);

            return tRepository.save(utask);
        }

        if(isManager || isOwner)
        {
            if(status == TaskStatus.IN_PROGRESS && utask.getStatus() == TaskStatus.ACCEPTANCE)
            {
                utask.setStatus(TaskStatus.IN_PROGRESS);
                return tRepository.save(utask);
            }
            if(status == TaskStatus.COMPLETED)
            {
                if(utask.getStatus() != TaskStatus.ACCEPTANCE)
                    throw new RuntimeException("Najpierw musi być ACCEPTANCE");

                utask.setStatus(TaskStatus.COMPLETED);
                return tRepository.save(utask);
            }

            if(status == TaskStatus.TODO)
            {
                utask.getAssignedUsers().clear();
                utask.setManager(null);
                utask.setNote(null);
                utask.setUrl(null);
                utask.setStatus(TaskStatus.TODO);
                return tRepository.save(utask);
            }

            if(status == TaskStatus.ACCEPTANCE)
            {
                if ((note == null || note.isBlank()) && (fileUrl == null || fileUrl.isBlank()))
                    throw new RuntimeException("Dodaj opis lub plik");
                System.out.println("NOTE: " + note);
                System.out.println("URL: " + fileUrl);
                utask.setNote(note);
                utask.setUrl(fileUrl);
                utask.setStatus(TaskStatus.ACCEPTANCE);

                return tRepository.save(utask);
            }
        }

        throw new RuntimeException("Niedozwolona operacja");
    }

    public Task updateTask(Long taskId, TUpdateDTO dto)
    {
        Task utask = tRepository.findByIdAndDeletedFalse(taskId).orElseThrow(() -> new RuntimeException("Task not found"));
        utask.setTitle(dto.title());
        utask.setDescription(dto.description());
        return tRepository.save(utask);
    }

    public List<Task> findProject(Long projectId) {
        List<Task> tasks = tRepository.findByProject_IdAndDeletedFalse(projectId);
        return tasks;
    }
    public List<Task> findUsers(Long userId)
    {
        return tRepository.findByAssignedUsers_IdAndDeletedFalse(userId);
    }

    public Page<Task> findAll(Pageable pageable) {
        return tRepository.findByDeletedFalse(pageable);
    }

    //Przypisanie użytkownika do Taska
    public Task assigned(Long taskId, Long userId)
    {

        Task assignedTask = tRepository.findByIdAndDeletedFalse(taskId)
                .orElseThrow(() -> new NotFoundException("Task not found"));
        User assignedUser = uRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        if(assignedTask.getStatus() != TaskStatus.IN_PROGRESS) {
            throw new RuntimeException("Nie można przypisać poza IN_PROGRESS");
        }
        if(!assignedTask.getProject().getMembers().contains(assignedUser))
        {
            throw new ConflictException("User is not a member of this project");
        }
        if (assignedTask.getAssignedUsers().contains(assignedUser)) {
            throw new ConflictException("User already assigned to this task");
        }
        assignedTask.getAssignedUsers().add(assignedUser);
        assignedTask.setStatus(TaskStatus.IN_PROGRESS);
        return tRepository.save(assignedTask);
    }
    //Usuwanie taska
    public void delete(Long id)
    {
        Task dtask = tRepository.findByIdAndDeletedFalse(id).orElseThrow(() -> new RuntimeException("Task not found"));
        dtask.setDeleted(true);
        tRepository.save(dtask);
    }
    // Usuwanie użytkownika z taska
    public Task removeUser(Long taskId, Long userId)
    {
        Task Task = tRepository.findByIdAndDeletedFalse(taskId)
                .orElseThrow(() -> new NotFoundException("Task not found"));
        User rmUser = uRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        Task.getAssignedUsers().remove(rmUser);
        return tRepository.save(Task);
    }
    // wysłanie powiadomień
    public void requestTask(Long userId, Long taskId)
    {
        User user = uRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(()-> new NotFoundException("User not found"));
        Task task = tRepository.findByIdAndDeletedFalse(taskId)
                .orElseThrow(() -> new NotFoundException("Task not found"));
        if (task.getAssignedUsers().contains(user)) {
            throw new ConflictException("Już jesteś przypisany do tego zadania");
        }
        if(task.getAssignedUsers().size()>=task.getMaxSlots())
        {
            throw new ConflictException("Task jest pełen");
        }
        if(task.getStatus() == TaskStatus.COMPLETED)
        {
            throw new RuntimeException("Nie można się zgłosić");
        }
        if(task.getStatus() == TaskStatus.TODO)
        {
            task.setStatus(TaskStatus.WAITING);
        }
        TaskAssignmentRequest request = new TaskAssignmentRequest();
        request.setUser(user);
        request.setTask(task);
        request.setStatus(RequestStatus.PENDING);
        reqRepository.save(request);
        tRepository.save(task);
        List<UserProject> owners = upRepository
                .findByProject_IdAndRoleIn(task.getProject().getId(), List.of(Role.OWNER));

        for(UserProject up : owners) {
            User manager = up.getUser();
            notifiService.create(
                    manager.getEmail(),
                    user.getUsername() + " chce dołączyć do zadania: " + task.getTitle(),
                    NotificationType.TASK_REQUEST,
                    task.getId(),
                    "TASK"
            );
        }
    }
    //akceptacja powiadomień
    //wszytko jest robione jako całość gwarantując integralność danych
    @Transactional
    public void acceptRequest(Long requestId, String username)
    {

        TaskAssignmentRequest request = reqRepository.findById(requestId)
                .orElseThrow(()->new NotFoundException("Nie znaleziono zapytania"));
        if(request.getStatus() != RequestStatus.PENDING)
        {
            throw new ConflictException("Zapytanie zostało obsłużone");
        }
        Task task = request.getTask();

        User currentUser = uRepository.findByEmailAndDeletedFalse(username)
                .orElseThrow();
        User user = request.getUser();
        Role role = pService.getUserRoleInProject(username, task.getProject().getId());
        if(!isManagerOrOwner(role,task,currentUser))
        {
            throw new RuntimeException("Brak uprawnień");
        }
        if(task.getAssignedUsers().size()>=task.getMaxSlots())
        {
            throw new ConflictException("Brak wolnych miejsc");
        }
        if(task.getAssignedUsers().contains(user))
        {
            throw new ConflictException("User już przypisany");
        }
        request.setStatus(RequestStatus.ACCEPTED);
        if(task.getManager() == null)
        {
            task.setManager(user);
        }
        task.getAssignedUsers().add(user);
        task.setStatus(TaskStatus.IN_PROGRESS);
        tRepository.save(task);
    }
    //odrzucanie powiadomień
    @Transactional
    public void rejectRequest(Long requestId, String username)
    {
     TaskAssignmentRequest request =reqRepository.findById(requestId)
             .orElseThrow(()->new NotFoundException("Nie znaleziono zapytania"));
     Task task = request.getTask();
     Role role = pService.getUserRoleInProject(username, task.getProject().getId());
     User currentUser = uRepository.findByEmailAndDeletedFalse(username)
                .orElseThrow();
     if(!isManagerOrOwner(role,task,currentUser))
     {
         throw new RuntimeException("Brak uprawnień");
     }
     if(request.getStatus() != RequestStatus.PENDING)
     {
         throw  new ConflictException("Zapytanie zostało obsłużone");
     }
     request.setStatus(RequestStatus.REJECTED);
    }
    @Transactional
    public void takeTask(Long taskId, String username)
    {
        Task task = tRepository.findByIdAndDeletedFalse(taskId)
                .orElseThrow(()->new RuntimeException("Nie znaleziono taska"));
        if(task.getStatus() != TaskStatus.TODO)
        {
            throw new RuntimeException("Task jest już przyjęty");
        }
        task.setStatus(TaskStatus.WAITING);
        tRepository.save(task);
    }
    public List<RequestDTO> getRequestsByProject(Long projectId)
    {
        return reqRepository.findByTask_Project_IdAndStatus(projectId, RequestStatus.PENDING)
                .stream()
                .map(r -> new RequestDTO(
                        r.getId(),
                        r.getUser().getUsername(),
                        r.getTask().getTitle()
                ))
                .toList();
    }
}
