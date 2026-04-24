package service;

import model.Director;
import model.Genre;
import repository.DirectorRepository;
import repository.GenreRepository;

import java.util.List;


public class MetadataService {
    private final DirectorRepository directorRepo;
    private final GenreRepository genreRepo;

    public MetadataService(DirectorRepository directorRepo, GenreRepository genreRepo) {
        this.directorRepo = directorRepo;
        this.genreRepo = genreRepo;
    }

    public List<Director> getAllDirectors() {
        return directorRepo.findAll();
    }

    public void addDirector(Director d) {
        directorRepo.save(d);
    }

    public List<Genre> getAllGenres() {
        return genreRepo.findAll();
    }

    public void addGenre(Genre g) {
        genreRepo.save(g);
    }
    
    public void deleteGenre(int id) {
        genreRepo.delete(id);
    }
    
    public void deleteDirector(int id) {
        directorRepo.delete(id);
    }
}
