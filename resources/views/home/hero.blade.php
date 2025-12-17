<!-- Hero Section -->


<section id="hero" class="hero">
    <div class="hero-content">
        <div class="text">
            <h1>Bring Your Favorite Characters to Life</h1>
            <p>Premium figurines from fantasy to reality – your ultimate figurine world starts here.</p>

            <a href="{{ Auth::check() ? url('all_collections') : route('login') }}" class="hero-btn">
                Start Collecting Now!
            </a>
        </div>

        <div class="image">
            <img src="images/hero-gif.gif" alt="Animated GIF">
        </div>
    </div>
</section>
