package com.ticketbooking.event.config;

import com.ticketbooking.event.entity.Event;
import com.ticketbooking.event.repository.EventRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

        private final EventRepository eventRepository;

        public DataInitializer(EventRepository eventRepository) {
                this.eventRepository = eventRepository;
        }

        @Override
        public void run(String... args) {
                if (eventRepository.count() > 0) {
                        return;
                }

               List<Event> initialEvents = List.of(
        new Event(
                "1",
                "Interstellar",
                "MOVIE",
                "Dublin",
                "Cineworld Dublin, Parnell St",
                "A team of explorers travels through a wormhole in search of a new home for humanity.",
                "2h 49m",
                8.9,
                "48.2K",
                13.50,
                "https://images.unsplash.com/photo-1536440136628-849c177e76a1?auto=format&fit=crop&w=600&q=80",
                "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=1200&q=80",
                "Sci-Fi, Adventure, Drama",
                "IMAX 3D, 4DX, 2D",
                "English, Spanish"),
        new Event(
                "2",
                "Coldplay: Music of the Spheres",
                "CONCERT",
                "Dublin",
                "3Arena, North Wall Quay, Dublin",
                "A sample Coldplay concert featuring popular songs, colourful stage lighting and live musical performances.",
                "3h 30m",
                9.4,
                "21.5K",
                45.00,
                "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=600&q=80",
                "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&w=1200&q=80",
                "Pop Rock, Alternative Rock, Live Music",
                "Standing GA, VIP Lounge",
                "Live"),
        new Event(
                "movie-001",
                "Inception",
                "MOVIE",
                "Dublin",
                "ODEON Point Square, Dublin",
                "A skilled thief enters the dreams of others and takes on a mission to plant an idea inside a subconscious mind.",
                "2h 28m",
                8.4,
                "14.8K",
                11.50,
                "https://images.unsplash.com/photo-1594909122845-11baa439b7bf?auto=format&fit=crop&w=600&q=80",
                "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=1200&q=80",
                "Sci-Fi, Action, Thriller",
                "Standard 2D, Dolby Atmos",
                "English"),
        new Event(
                "concert-001",
                "Ed Sheeran Live",
                "CONCERT",
                "Dublin",
                "The Olympia Theatre, Dublin",
                "A sample live concert featuring acoustic guitar performances and popular songs by Ed Sheeran.",
                "2h 45m",
                9.1,
                "9.3K",
                32.00,
                "https://images.unsplash.com/photo-1465847899084-d164df4dedc6?auto=format&fit=crop&w=600&q=80",
                "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&w=1200&q=80",
                "Pop, Acoustic, Live Music",
                "General Admission",
                "Live Audio"),
        new Event(
                "movie-002",
                "Dune: Part Two",
                "MOVIE",
                "Cork",
                "The Gate Cinema, Cork",
                "Paul Atreides joins the Fremen on a journey of revenge, survival and the struggle for control of Arrakis.",
                "2h 46m",
                8.7,
                "31.0K",
                12.00,
                "https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?auto=format&fit=crop&w=600&q=80",
                "https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&w=1200&q=80",
                "Sci-Fi, Adventure, Action",
                "IMAX 2D, Standard",
                               "English"));

        eventRepository.saveAll(initialEvents);
    }
}